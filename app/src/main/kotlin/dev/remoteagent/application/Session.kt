package dev.remoteagent.application

sealed class Session {
    /** A folha Máquina, aberta por cima da tela. */
    abstract val sheet: MachineSheet?

    abstract fun withSheet(sheet: MachineSheet?): Session

    data class Connect(
        val form: ConnectForm,
    ) : Session() {
        override val sheet: MachineSheet? = null

        override fun withSheet(sheet: MachineSheet?): Session = this
    }

    data class Spaces(
        val form: SpacesForm,
        override val sheet: MachineSheet? = null,
    ) : Session() {
        override fun withSheet(sheet: MachineSheet?): Session = copy(sheet = sheet)
    }

    data class Space(
        val form: SpaceForm,
        override val sheet: MachineSheet? = null,
    ) : Session() {
        override fun withSheet(sheet: MachineSheet?): Session = copy(sheet = sheet)
    }

    data class Conversation(
        val form: ConversationForm,
        override val sheet: MachineSheet? = null,
    ) : Session() {
        override fun withSheet(sheet: MachineSheet?): Session = copy(sheet = sheet)
    }
}
