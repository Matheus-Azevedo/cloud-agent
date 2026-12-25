package dev.remoteagent.application

import dev.remoteagent.domain.Folder
import dev.remoteagent.repositoryFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldersTest {
    @Test
    fun firstVisitShowsTheAddressAndDoesNotCall() {
        val catalog = FakeFoldersCatalog()
        val session = OpenFolders(MemoryMachineStore(), catalog).prepare()
        val form = folders(session)

        assertTrue(form.showsAsk)
        assertEquals("Endereço", form.addressLabel)
        assertEquals("Segredo", form.secretLabel)
        assertEquals("Usar esta máquina", form.saveLabel)
        assertTrue(catalog.lists.isEmpty())
        assertTrue(catalog.opens.isEmpty())
    }

    @Test
    fun savingListsAndClearsTheSecret() {
        val secret = localSecret()
        val store = MemoryMachineStore()
        val catalog = FakeFoldersCatalog()
        catalog.read =
            FolderRead.Ready(
                listOf(Folder("Neoron Direct", "/home/ana/dev/Neoron/neoron-direct")),
            )
        val useCase = OpenFolders(store, catalog)
        val asking = folders(useCase.prepare())
        val session =
            useCase.save(
                asking.copy(addressDraft = "http://192.168.0.8:8765", secretDraft = secret),
            )
        val form = folders(session)

        assertEquals("http://192.168.0.8:8765", catalog.lists.single().first)
        assertEquals(secret, catalog.lists.single().second)
        assertEquals("", form.secretDraft)
        assertFalse(form.addressDraft.contains(secret))
        assertFalse(form.phrase.contains(secret))
        assertEquals("Neoron Direct", form.folders.single().name)
    }

    @Test
    fun twoFoldersShowNameAndPath() {
        val form = listed(twoFolders())

        assertEquals("Diretório local", form.title)
        assertEquals(
            "Diretórios cadastrados neste computador. Para incluir outro, use a página aberta nele.",
            form.phrase,
        )
        assertEquals("Diretórios", form.foldersLabel)
        assertEquals("Neoron Direct", form.folders[0].name)
        assertEquals("/home/ana/dev/Neoron/neoron-direct", form.folders[0].path)
        assertEquals("Farmácia digital", form.folders[1].name)
        assertEquals("/home/ana/dev/Inova/farmacia_digital_do_brasil", form.folders[1].path)
        assertFalse(form.showsEmpty)
    }

    @Test
    fun emptyProcessHidesRetry() {
        val catalog = catalogWith(FolderRead.Empty)
        val form = listed(catalog)

        assertTrue(form.showsEmpty)
        assertEquals("Nenhum diretório ainda.", form.emptyCopy)
        assertFalse(form.showsRetry)
    }

    @Test
    fun unreachableProcessOffersRetry() {
        val form = listed(catalogWith(FolderRead.Unreachable))

        assertTrue(form.folders.isEmpty())
        assertTrue(form.showsRetry)
        assertEquals(FoldersForm.UNREACHABLE, form.notice)
    }

    @Test
    fun retryAsksAgain() {
        val catalog = catalogWith(FolderRead.Unreachable)
        val useCase = OpenFolders(savedStore(), catalog)
        val failed = folders(useCase.load(FoldersForm.asking()))
        catalog.read = FolderRead.Empty
        useCase.retry(failed)

        assertEquals(2, catalog.lists.size)
        assertEquals(catalog.lists[0].second, catalog.lists[1].second)
    }

    @Test
    fun tappingAFolderOpensTheConversationWithoutPost() {
        val catalog = catalogWith(twoFolders())
        val folders = OpenFolders(savedStore(), catalog)
        val listed = folders(folders.load(FoldersForm.asking()))
        val session = OpenConversation(savedStore(), catalog).begin(listed, "Neoron Direct")
        val form = (session as Session.Conversation).form

        assertEquals("Neoron Direct", form.folder)
        assertEquals("Prompt", form.promptLabel)
        assertEquals("Enviar", form.sendLabel)
        assertTrue(catalog.opens.isEmpty())
    }

    @Test
    fun blankPromptDoesNotPost() {
        val catalog = catalogWith(twoFolders())
        val listed = folders(OpenFolders(savedStore(), catalog).load(FoldersForm.asking()))
        val conversation = OpenConversation(savedStore(), catalog)
        val form = (conversation.begin(listed, "Neoron Direct") as Session.Conversation).form
        conversation.send(form.copy(prompt = "  "))

        assertTrue(catalog.opens.isEmpty())
    }

    @Test
    fun openedRunStaysOnTheConversation() {
        val catalog = catalogWith(twoFolders())
        catalog.outcome = LocalRunOutcome.Opened("agent-1", "run-1")
        val listed = folders(OpenFolders(savedStore(), catalog).load(FoldersForm.asking()))
        val conversation = OpenConversation(savedStore(), catalog)
        val form = (conversation.begin(listed, "Neoron Direct") as Session.Conversation).form
        val session = conversation.send(form.copy(prompt = "acrescente um teste"))
        val opened = (session as Session.Conversation).form
        val sent = catalog.opens.single()

        assertEquals("Neoron Direct", sent.folder)
        assertEquals("acrescente um teste", sent.prompt)
        assertEquals("Run aberta neste diretório.", FoldersForm.OPENED)
        assertNull(opened.notice)
        assertEquals("agent-1", opened.agentId)
        assertEquals("run-1", opened.runId)
        assertFalse(sent.address.contains("api.cursor.com"))
    }

    @Test
    fun missingPlatformKeyShowsTheNotice() {
        assertNotice(LocalRunOutcome.NoPlatformKey, FoldersForm.NO_KEY)
    }

    @Test
    fun missingFolderShowsTheNotice() {
        assertEquals("Esse diretório não está na lista.", FoldersForm.MISSING)
        assertNotice(LocalRunOutcome.MissingFolder, FoldersForm.MISSING)
    }

    @Test
    fun runThatDidNotStartShowsTheNotice() {
        assertNotice(LocalRunOutcome.NotStarted, FoldersForm.NOT_STARTED)
    }

    @Test
    fun postTransportUsesTheUnreachableNotice() {
        assertNotice(LocalRunOutcome.Unreachable, FoldersForm.UNREACHABLE)
    }

    @Test
    fun openingWithSavedMachineListsFolders() {
        val catalog = catalogWith(twoFolders())
        val useCase = OpenFolders(savedStore(), catalog)
        val opening = folders(useCase.prepare())

        assertFalse(opening.showsAsk)
        assertTrue(catalog.lists.isEmpty())
        val form = folders(useCase.load(opening))

        assertEquals("Diretório local", form.title)
        assertEquals(1, catalog.lists.size)
        val address = catalog.lists.single().first
        assertEquals("http://192.168.0.8:8765", address)
        assertFalse(address.contains("api.cursor.com"))
    }

    @Test
    fun rootBarHasNoBack() {
        val source = repositoryFile("app/src/main/kotlin/dev/remoteagent/ui/FoldersScreen.kt").readText()

        assertTrue(source.contains("AppBar(title = form.title)"))
        assertFalse(source.contains("onBack"))
    }

    @Test
    fun leavingTheConversationKeepsTheList() {
        val catalog = catalogWith(twoFolders())
        val listed = folders(OpenFolders(savedStore(), catalog).load(FoldersForm.asking()))
        val conversation = OpenConversation(savedStore(), catalog)
        val opened = (conversation.begin(listed, "Neoron Direct") as Session.Conversation).form
        val back = folders(conversation.close(opened))

        assertTrue(back === listed)
        assertEquals(1, catalog.lists.size)
    }

    @Test
    fun firstVisitOffersCableWifiAndTunnel() {
        val form = folders(OpenFolders(MemoryMachineStore(), FakeFoldersCatalog()).prepare())

        assertEquals("Cabo", form.cableLabel)
        assertEquals("Wi-Fi", form.wifiLabel)
        assertEquals("Túnel", form.tunnelLabel)
        assertEquals(FoldersForm.WIFI_HELP, form.pathHelp)
        assertFalse(form.showsDisconnect)
    }

    @Test
    fun cableFillsTheAddressAndWifiClearsIt() {
        val cable = FoldersForm.asking().choose(MachinePath.Cable)
        val wifi = cable.choose(MachinePath.Wifi)

        assertEquals("http://127.0.0.1:8765", cable.addressDraft)
        assertEquals(FoldersForm.CABLE_HELP, cable.pathHelp)
        assertEquals("", wifi.addressDraft)
        assertEquals(FoldersForm.TUNNEL_HELP, wifi.choose(MachinePath.Tunnel).pathHelp)
    }

    @Test
    fun refreshAsksTheProcessAgain() {
        val catalog = catalogWith(twoFolders())
        val useCase = OpenFolders(savedStore(), catalog)
        val listed = folders(useCase.load(FoldersForm.asking()))

        assertTrue(listed.showsRefresh)
        assertEquals("Atualizar", listed.refreshLabel)
        useCase.retry(listed)

        assertEquals(2, catalog.lists.size)
    }

    @Test
    fun dropKeepsTheSavedPath() {
        val store = savedStore()
        val catalog = catalogWith(twoFolders())
        val useCase = OpenFolders(store, catalog)
        val listed = folders(useCase.load(FoldersForm.asking()))
        catalog.read = FolderRead.Unreachable
        val failed = folders(useCase.retry(listed))

        assertTrue(failed.showsRetry)
        assertTrue(failed.showsDisconnect)
        assertFalse(failed.showsAsk)
        assertEquals(MachinePath.Wifi, failed.path)
        assertEquals("Conectado por Wi-Fi.", failed.connectedLine)
        assertEquals(FoldersForm.UNREACHABLE, failed.notice)
        assertTrue(store.load() != null)
    }

    @Test
    fun disconnectReturnsToTheChoiceWithoutAnotherCall() {
        val store = savedStore()
        val catalog = catalogWith(twoFolders())
        val useCase = OpenFolders(store, catalog)
        val listed = folders(useCase.load(FoldersForm.asking()))
        val session = useCase.disconnect(listed)
        val form = folders(session)

        assertTrue(form.showsAsk)
        assertEquals("Desconectar", listed.disconnectLabel)
        assertTrue(store.load() == null)
        assertEquals(1, catalog.lists.size)
    }

    @Test
    fun readyFolderShowsTheAccountModel() {
        val catalog = catalogWith(twoFolders())
        catalog.models =
            LocalModels.Ready(
                models = listOf(ModelChoice("grok-4.7", "Grok 4.7")),
                selectedId = "grok-4.7",
                params = emptyList(),
                failed = false,
            )
        val form = listed(catalog)

        assertTrue(form.showsModel)
        assertEquals("Grok 4.7", form.currentModelLabel)
        assertEquals("Padrão da conta", form.withModel(null).currentModelLabel)
    }

    private fun assertNotice(
        outcome: LocalRunOutcome,
        notice: String,
    ) {
        val catalog = catalogWith(twoFolders())
        catalog.outcome = outcome
        val useCase = OpenFolders(savedStore(), catalog)
        val selected = folders(useCase.select(folders(useCase.load(FoldersForm.asking())), "Neoron Direct"))
        val form = folders(useCase.open(selected.copy(prompt = "acrescente um teste")))

        assertEquals(notice, form.notice)
    }

    private fun listed(read: FolderRead): FoldersForm = listed(catalogWith(read))

    private fun listed(catalog: FakeFoldersCatalog): FoldersForm {
        val session = OpenFolders(savedStore(), catalog).load(FoldersForm.asking())
        return folders(session)
    }

    private fun folders(session: Session): FoldersForm = (session as Session.Folders).form

    private fun savedStore(): MemoryMachineStore {
        val store = MemoryMachineStore()
        store.save("http://192.168.0.8:8765", localSecret(), MachinePath.Wifi)
        return store
    }

    private fun twoFolders(): FolderRead =
        FolderRead.Ready(
            listOf(
                Folder("Neoron Direct", "/home/ana/dev/Neoron/neoron-direct"),
                Folder("Farmácia digital", "/home/ana/dev/Inova/farmacia_digital_do_brasil"),
            ),
        )

    private fun catalogWith(read: FolderRead): FakeFoldersCatalog {
        val catalog = FakeFoldersCatalog()
        catalog.read = read
        return catalog
    }
}

internal class MemoryMachineStore : MachineStore {
    private var target: MachineTarget? = null

    override fun load(): MachineTarget? = target

    override fun save(
        address: String,
        secret: String,
        path: MachinePath,
    ) {
        target = MachineTarget(address, secret, path)
    }

    override fun clear() {
        target = null
    }
}

internal class FakeFoldersCatalog : FoldersCatalog {
    var read: FolderRead = FolderRead.Empty
    var outcome: LocalRunOutcome = LocalRunOutcome.Opened("agent-1", "run-1")
    val lists: MutableList<Pair<String, String>> = mutableListOf()
    val opens: MutableList<SentRun> = mutableListOf()

    override fun list(
        address: String,
        secret: String,
    ): FolderRead {
        lists += address to secret
        return read
    }

    override fun open(
        address: String,
        secret: String,
        folder: String,
        prompt: String,
    ): LocalRunOutcome {
        opens += SentRun(address, secret, folder, prompt)
        return outcome
    }

    override fun conversations(
        address: String,
        secret: String,
    ): List<dev.remoteagent.domain.Conversation> = emptyList()

    override fun read(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): Transcript = Transcript(emptyList(), "", true)

    override fun continueRun(
        address: String,
        secret: String,
        agentId: String,
        prompt: String,
    ): LocalRunOutcome = outcome

    override fun cancel(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): LocalCancel = LocalCancel.Cancelled

    override fun commands(
        address: String,
        secret: String,
        folder: String,
    ): List<dev.remoteagent.domain.FolderCommand> = emptyList()

    var models: LocalModels = LocalModels.NoKey

    override fun localModels(
        address: String,
        secret: String,
    ): LocalModels = models

    override fun saveModel(
        address: String,
        secret: String,
        modelId: String?,
        params: List<ModelParamSelection>,
    ): Boolean = true
}

internal data class SentRun(
    val address: String,
    val secret: String,
    val folder: String,
    val prompt: String,
)
