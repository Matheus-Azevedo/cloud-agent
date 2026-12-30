package dev.remoteagent.application

import dev.remoteagent.domain.Machine
import dev.remoteagent.domain.MachinePath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MachineTest {
    private val secret = localSecret()
    private val both = mapOf(MachinePath.Cable to MachinePath.CABLE_ADDRESS, MachinePath.Wifi to WIFI)

    @Test
    fun firstOpeningAsksToConnectWithoutCalling() {
        val catalog = FakeCatalog()
        val session = OpenMachine(MemoryMachineStore(), catalog).start()

        assertEquals("Conectar", (session as Session.Connect).form.title)
        assertTrue(catalog.calls.isEmpty())
    }

    @Test
    fun savedMachineOpensSpacesThroughTheActivePath() {
        val bench = Bench(both, MachinePath.Cable, secret)

        assertTrue(bench.machines.start() is Session.Spaces)
        bench.load()
        assertEquals("GET /pastas ${MachinePath.CABLE_ADDRESS}", bench.catalog.calls.first())
    }

    @Test
    fun connectingSavesTheMachineAndOpensSpaces() {
        val store = MemoryMachineStore()
        val form = ConnectForm(address = " $WIFI ", secret = secret)
        val session = OpenMachine(store, FakeCatalog()).connect(form)

        assertTrue(session is Session.Spaces)
        assertEquals(Machine(secret, mapOf(MachinePath.Wifi to WIFI), MachinePath.Wifi), store.machine)
    }

    @Test
    fun typedAddressIsSavedAsItIsUsed() {
        listOf("192.168.0.8:8765", "http://192.168.0.8:8765/").forEach { typed ->
            val store = MemoryMachineStore()
            OpenMachine(store, FakeCatalog()).connect(ConnectForm(address = typed, secret = secret))

            assertEquals(WIFI, store.machine!!.address)
        }
    }

    @Test
    fun machineSavedBeforeEncryptionShowsTheAddressInUse() {
        val bench = Bench(mapOf(MachinePath.Wifi to "http://192.168.0.8:8765"), secret = secret)

        assertEquals(WIFI, bench.machines.sheet()!!.addresses[MachinePath.Wifi])
    }

    @Test
    fun differentVersionsSaySoAndSaveNothing() {
        val store = MemoryMachineStore()
        val catalog = FakeCatalog()
        catalog.answers[WIFI] = FolderRead.Outdated
        val session = OpenMachine(store, catalog).connect(ConnectForm(address = WIFI, secret = secret))

        assertEquals(Notices.OUTDATED, (session as Session.Connect).form.notice)
        assertNull(store.machine)

        val bench = Bench(secret = secret)
        bench.catalog.answers[WIFI] = FolderRead.Outdated
        val opened = bench.load() as Session.Spaces
        assertEquals("O app e o computador estão em versões diferentes.", opened.form.downCopy)
        assertNull(opened.sheet)
    }

    @Test
    fun refusedSecretSavesNothing() {
        val store = MemoryMachineStore()
        val catalog = FakeCatalog()
        catalog.answers[WIFI] = FolderRead.Refused
        val session = OpenMachine(store, catalog).connect(ConnectForm(address = WIFI, secret = secret))

        assertEquals("Segredo recusado.", (session as Session.Connect).form.notice)
        assertNull(store.machine)
    }

    @Test
    fun cableFillsTheAddressAndWifiClearsIt() {
        val cable = ConnectForm().choose(MachinePath.Cable)

        assertEquals("http://127.0.0.1:8765", cable.address)
        assertEquals("", cable.choose(MachinePath.Wifi).address)
    }

    @Test
    fun sheetShowsWhichPathsAnswer() {
        val bench = Bench(both, secret = secret)
        bench.catalog.down(WIFI)
        val sheet = bench.machines.sheet()!!.copy(answered = bench.machines.answering())
        val badges = sheet.rows.associate { row -> row.path to row.badge }

        assertEquals("No ar", badges[MachinePath.Cable])
        assertEquals("Em uso", badges[MachinePath.Wifi])
        assertNull(badges[MachinePath.Tunnel])
        assertEquals("Sem endereço. Toque para incluir.", sheet.rows.last().detail)
    }

    @Test
    fun switchingKeepsTheSecretAndReadsThroughTheNewPath() {
        val bench = Bench(both, secret = secret)

        assertTrue(bench.machines.use(MachinePath.Cable))
        assertEquals(MachinePath.Cable, bench.store.machine!!.active)
        assertEquals(secret, bench.store.machine!!.secret)
        assertEquals(both, bench.store.machine!!.addresses)
        bench.load()
        assertEquals("GET /pastas ${MachinePath.CABLE_ADDRESS}", bench.catalog.calls.first())
        assertEquals(setOf(secret), bench.catalog.secrets)
    }

    @Test
    fun pathWithoutAddressIsNotUsed() {
        val bench = Bench(secret = secret)

        assertFalse(bench.machines.use(MachinePath.Tunnel))
        assertEquals(MachinePath.Wifi, bench.store.machine!!.active)
    }

    @Test
    fun newAddressIsSavedAndUsedWithTheSameSecret() {
        val bench = Bench(secret = secret)
        val sheet =
            bench.machines
                .sheet()!!
                .edit(MachinePath.Tunnel)
                .copy(draft = TUNNEL)

        assertEquals("Endereço do Túnel", sheet.addressTitle)
        assertNull(bench.machines.saveAddress(sheet))
        assertEquals(TUNNEL, bench.store.machine!!.address)
        assertEquals(WIFI, bench.store.machine!!.addresses[MachinePath.Wifi])
        assertEquals(setOf(secret), bench.catalog.secrets)
    }

    @Test
    fun addressThatDoesNotAnswerIsNotSaved() {
        val bench = Bench(secret = secret)
        bench.catalog.down(TUNNEL)
        val sheet =
            bench.machines
                .sheet()!!
                .edit(MachinePath.Tunnel)
                .copy(draft = TUNNEL)

        assertEquals(Notices.UNREACHABLE, bench.machines.saveAddress(sheet)!!.notice)
        assertEquals(MachinePath.Wifi, bench.store.machine!!.active)
        assertNull(bench.store.machine!!.addresses[MachinePath.Tunnel])
    }

    @Test
    fun forgettingClearsTheMachine() {
        val bench = Bench(both, secret = secret)

        assertTrue(bench.machines.forget() is Session.Connect)
        assertNull(bench.store.machine)
    }

    @Test
    fun fallenPathAsksBeforeSwitching() {
        val bench = Bench(mapOf(MachinePath.Wifi to WIFI, MachinePath.Tunnel to TUNNEL))
        bench.catalog.down(WIFI)
        val sheet = bench.load().sheet!!

        assertEquals(MachineSheet.Step.Fallen, sheet.step)
        assertEquals("O Wi-Fi não responde", sheet.fallenTitle)
        assertEquals(MachinePath.Tunnel, sheet.alternative)
        assertEquals(MachinePath.Wifi, bench.store.machine!!.active)
    }

    @Test
    fun noPathAnsweringOffersRetry() {
        val bench = Bench(mapOf(MachinePath.Wifi to WIFI, MachinePath.Tunnel to TUNNEL))
        bench.catalog.down(WIFI, TUNNEL)
        val session = bench.load() as Session.Spaces

        assertNull(session.sheet)
        assertEquals(SpacesForm.Phase.Down, session.form.phase)
        assertEquals("O processo desta máquina não respondeu.", session.form.notice)
        assertFalse(session.form.link.up)
        assertFalse(session.form.refused)
    }

    @Test
    fun refusedSecretOffersToReplaceIt() {
        val bench = Bench(both, secret = secret)
        bench.catalog.accepts = "outro"
        val session = bench.load() as Session.Spaces

        assertTrue(session.form.refused)
        assertEquals("O computador recusou o segredo gravado neste celular.", session.form.downCopy)
    }

    @Test
    fun newSecretIsSavedAndTheAddressesStay() {
        val bench = Bench(both, secret = secret)
        bench.catalog.accepts = "novo"
        val sheet =
            bench.machines
                .sheet()!!
                .replaceSecret()

        assertFalse(sheet.canSaveSecret)
        assertNull(bench.machines.saveSecret(sheet.copy(secret = " novo ")))
        assertEquals(Machine("novo", both, MachinePath.Wifi), bench.store.machine)
        assertEquals("GET /pastas $WIFI", bench.catalog.calls.single())
        assertEquals(SpacesForm.Phase.Ready, bench.loaded().phase)
    }

    @Test
    fun secretThatIsNotAcceptedKeepsTheSavedOne() {
        val bench = Bench(both, secret = secret)
        bench.catalog.accepts = "novo"
        val sheet =
            bench.machines
                .sheet()!!
                .replaceSecret()
                .copy(secret = "errado", saving = true)
        val refused = bench.machines.saveSecret(sheet)!!

        assertEquals(MachineSheet.Step.Secret, refused.step)
        assertEquals("Segredo recusado.", refused.notice)
        assertTrue(refused.canSaveSecret)

        bench.catalog.accepts = null
        bench.catalog.down(WIFI)
        assertEquals(Notices.UNREACHABLE, bench.machines.saveSecret(sheet)!!.notice)
        assertEquals(secret, bench.store.machine!!.secret)
    }

    @Test
    fun savingTheSecretKeepsWhatChangedMeanwhile() {
        val bench = Bench(both, secret = secret)
        val sheet =
            bench.machines
                .sheet()!!
                .replaceSecret()
                .copy(secret = "novo")
        bench.catalog.onList = { bench.machines.use(MachinePath.Cable) }

        assertNull(bench.machines.saveSecret(sheet))
        assertEquals(Machine("novo", both, MachinePath.Cable), bench.store.machine)

        bench.catalog.onList = { bench.machines.forget() }
        assertNull(bench.machines.saveSecret(sheet))
        assertNull(bench.store.machine)
    }

    @Test
    fun backFromTheSecretReturnsToWhereItWasOpened() {
        val sheet = Bench(both, secret = secret).machines.sheet()!!

        assertNull(sheet.replaceSecret(direct = true).back())
        val back = sheet.replaceSecret().copy(secret = "novo").back()!!
        assertEquals(MachineSheet.Step.Paths, back.step)
        assertEquals("", back.secret)
    }

    @Test
    fun formsDoNotPrintTheSecret() {
        val form = ConnectForm(address = WIFI, secret = secret)
        val machine = Machine(secret, both, MachinePath.Wifi)

        assertFalse(Session.Connect(form).toString().contains(secret))
        assertFalse(machine.toString().contains(secret))
        val sheet = MachineSheet(MachineSheet.Step.Secret, MachinePath.Wifi, both, secret = secret)
        assertFalse(Session.Spaces(SpacesForm(Link(MachinePath.Wifi)), sheet).toString().contains(secret))
    }
}
