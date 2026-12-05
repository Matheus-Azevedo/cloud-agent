package dev.remoteagent.application

import dev.remoteagent.domain.Account
import dev.remoteagent.domain.Validation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class ValidateKeyTest {
    @Test
    fun acceptedAccountIsStoredAndHiddenFromTheScreen() {
        val secret = localSecret()
        val account = Account("Celular", "ana.ribeiro@example.com")
        val lookup = FakeLookup(Validation.Accepted(account))
        val vault = FakeVault()

        val session = ValidateKey(lookup, vault).execute(secret)

        val agents = session as Session.Agents
        assertEquals(secret, vault.savedSecret)
        assertEquals(account, vault.load())
        assertEquals(AgentsForm.Phase.Loading, agents.form.phase)
        assertEquals("Chave gravada neste aparelho.", agents.form.notice)
        assertTrue(agents.form.listsAgents)
        assertFalse(visibleAgents(agents.form).contains(secret))
    }

    @Test
    fun rejectedKeyIsNotStored() {
        val vault = FakeVault()
        val session = ValidateKey(FakeLookup(Validation.Rejected), vault).execute(localSecret())

        val form = (session as Session.Key).form
        assertNull(vault.load())
        assertEquals("", form.draft)
        assertEquals("", form.visibleField)
        assertEquals("Esta chave não serve.", form.help)
        assertEquals("Não gravamos a chave.", form.notice)
    }

    @Test
    fun forbiddenKeyIsNotStored() {
        val vault = FakeVault()
        val session = ValidateKey(FakeLookup(Validation.Forbidden), vault).execute(localSecret())

        val form = (session as Session.Key).form
        assertNull(vault.load())
        assertEquals("", form.visibleField)
        assertEquals("Esta chave não tem permissão para a API.", form.help)
        assertEquals("Não gravamos a chave.", form.notice)
    }

    @Test
    fun offlineKeyIsNotStored() {
        val secret = localSecret()
        val vault = FakeVault()
        val session = ValidateKey(FakeLookup(Validation.Offline), vault).execute(secret)

        val form = (session as Session.Key).form
        assertNull(vault.load())
        assertEquals("Sem rede. A chave não foi gravada.", form.notice)
        assertTrue(form.masked)
        assertFalse(form.visibleField.contains(secret))
    }

    @Test
    fun unexpectedResponseIsNotStored() {
        val vault = FakeVault()
        val session = ValidateKey(FakeLookup(Validation.Unexpected), vault).execute(localSecret())

        val form = (session as Session.Key).form
        assertNull(vault.load())
        assertEquals("Não gravamos a chave.", form.notice)
    }

    @Test
    fun blankDraftDoesNotCallTheApi() {
        val lookup = FakeLookup(Validation.Rejected)
        val vault = FakeVault()

        val session = ValidateKey(lookup, vault).execute("   ")

        assertEquals(0, lookup.calls)
        assertNull(vault.load())
        assertTrue(session is Session.Key)
    }

    private class FakeLookup(
        private val result: Validation,
    ) : AccountLookup {
        var calls: Int = 0

        override fun lookup(secret: String): Validation {
            calls += 1
            return result
        }
    }
}

class KeyFormTest {
    @Test
    fun idleKeyScreenShowsTheMockupCopy() {
        val form = KeyForm.idle()

        assertEquals("Remote-Agent", form.title)
        assertEquals("A chave é da sua conta e fica só neste aparelho.", form.phrase)
        assertEquals("Chave da API", form.label)
        assertEquals("Crie em Grok Dashboard → API Keys.", form.help)
        assertEquals("Validar", form.buttonLabel)
        assertTrue(form.asksForKey)
        assertFalse(form.listsAgents)
    }

    @Test
    fun validatingMasksTheField() {
        val secret = localSecret()
        val form = KeyForm.validating(secret)

        assertFalse(form.fieldEnabled)
        assertTrue(form.masked)
        assertTrue(form.busy)
        assertFalse(form.visibleField.contains(secret))
        assertEquals("Conferindo a conta.", form.help)
        assertEquals("Validar", form.buttonLabel)
    }
}

class InstallationTest {
    @Test
    fun emptyVaultAsksForTheKey() {
        val session = ReadInstallation(FakeVault()).execute()

        val form = (session as Session.Key).form
        assertTrue(form.asksForKey)
        assertFalse(form.listsAgents)
    }

    @Test
    fun savedKeyOpensTheAgentList() {
        val secret = localSecret()
        val vault = FakeVault()
        vault.save(secret, Account("Celular", "ana.ribeiro@example.com"))

        val form = (ReadInstallation(vault).execute() as Session.Agents).form

        assertEquals(AgentsForm.Phase.Loading, form.phase)
        assertTrue(form.listsAgents)
        assertNull(form.notice)
        assertFalse(visibleAgents(form).contains(secret))
    }

    @Test
    fun settingsShowsNameAndEmail() {
        val secret = localSecret()
        val vault = FakeVault()
        vault.save(secret, Account("Celular", "ana.ribeiro@example.com"))

        val form = (OpenSettings(vault).execute(AgentsForm.loading(null)) as Session.Settings).form

        assertEquals("Celular", form.keyName)
        assertEquals("ana.ribeiro@example.com", form.email)
        assertEquals("A chave desta instalação. Apagar tira o acesso deste aparelho.", form.phrase)
        assertTrue(form.about.contains("Projeto não oficial"))
        assertTrue(form.about.contains("Remote Control do iOS."))
        assertFalse(visibleText(form).contains(secret))
    }

    @Test
    fun settingsShowsMissingEmail() {
        val vault = FakeVault()
        vault.save(localSecret(), Account("CI da loja", null))

        val form = (OpenSettings(vault).execute(AgentsForm.loading(null)) as Session.Settings).form

        assertEquals("CI da loja", form.keyName)
        assertNull(form.email)
        assertEquals("Sem e-mail nesta chave.", form.missingEmail)
    }

    @Test
    fun confirmedDeleteReturnsToTheKeyScreen() {
        val vault = FakeVault()
        vault.save(localSecret(), Account("Celular", null))

        val session = DeleteKey(vault).confirm()

        val form = (session as Session.Key).form
        assertNull(vault.load())
        assertTrue(form.asksForKey)
        assertEquals("Entre com a sua chave para ver os agentes.", form.notice)
        assertFalse(form.noticeIsError)
    }

    @Test
    fun cancelledDeleteKeepsTheAccount() {
        val vault = FakeVault()
        val account = Account("Celular", "ana.ribeiro@example.com")
        vault.save(localSecret(), account)
        val open =
            SettingsForm(
                keyName = account.keyName,
                email = account.email,
                notice = null,
                confirming = true,
            )

        val session = DeleteKey(vault).cancel(open)

        assertEquals(account, vault.load())
        assertFalse((session as Session.Settings).form.confirming)
    }
}

internal fun localSecret(): String = "valor-" + UUID.randomUUID()

internal fun visibleAgents(form: AgentsForm): String =
    listOfNotNull(
        form.title,
        form.phrase,
        form.emptyCopy,
        form.notice,
        form.moreLabel,
        form.createLabel,
        form.retryLabel,
        form.settingsLabel,
    ).plus(form.lines.flatMap { line -> listOf(line.name, line.stateLabel, line.whenLabel) })
        .joinToString("\n")

internal fun visibleText(form: SettingsForm): String =
    listOfNotNull(
        form.title,
        form.phrase,
        form.about,
        form.keyName,
        form.email,
        form.missingEmail,
        form.notice,
        form.deleteLabel,
        form.confirmTitle,
        form.confirmBody,
        form.cancelLabel,
    ).joinToString("\n")

internal class FakeVault : CredentialVault {
    var savedSecret: String? = null
    private var account: Account? = null

    override fun save(
        secret: String,
        account: Account,
    ) {
        savedSecret = secret
        this.account = account
    }

    override fun load(): Account? = account

    override fun readSecret(): String? = if (account == null) null else savedSecret

    override fun delete() {
        savedSecret = null
        account = null
    }
}
