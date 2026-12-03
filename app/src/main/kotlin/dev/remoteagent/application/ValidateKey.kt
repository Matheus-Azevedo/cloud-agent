package dev.remoteagent.application

import dev.remoteagent.domain.Validation

class ValidateKey(
    private val lookup: AccountLookup,
    private val vault: CredentialVault,
) {
    fun execute(draft: String): Session {
        if (draft.isBlank()) {
            return Session.Key(KeyForm.idle())
        }
        return when (val result = lookup.lookup(draft)) {
            is Validation.Accepted -> {
                vault.save(draft, result.account)
                Session.Settings(
                    SettingsForm(
                        keyName = result.account.keyName,
                        email = result.account.email,
                        notice = "Chave gravada neste aparelho.",
                        confirming = false,
                    ),
                )
            }

            Validation.Rejected -> {
                Session.Key(KeyForm(KeyForm.Phase.Rejected, ""))
            }

            Validation.Forbidden -> {
                Session.Key(KeyForm(KeyForm.Phase.Forbidden, ""))
            }

            Validation.Offline -> {
                Session.Key(KeyForm(KeyForm.Phase.Offline, draft))
            }

            Validation.Unexpected -> {
                Session.Key(KeyForm(KeyForm.Phase.Unexpected, draft))
            }
        }
    }
}
