package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.Folder

class OpenSpaces(
    private val store: MachineStore,
    private val catalog: FoldersCatalog,
    private val machines: OpenMachine,
) {
    fun load(form: SpacesForm): Session {
        val machine = store.load() ?: return Session.Connect(ConnectForm())
        val current = form.copy(link = form.link.copy(path = machine.active))
        return when (val read = catalog.list(machine.address, machine.secret)) {
            is FolderRead.Ready -> {
                Session.Spaces(current.listed(read.folders, catalog.conversations(machine.address, machine.secret)))
            }

            FolderRead.Empty -> {
                Session.Spaces(current.listed(emptyList(), emptyList()))
            }

            FolderRead.Refused -> {
                Session.Spaces(current.down(Notices.REFUSED))
            }

            FolderRead.Outdated -> {
                Session.Spaces(current.down(Notices.OUTDATED))
            }

            FolderRead.Unreachable -> {
                Session.Spaces(current.down(Notices.UNREACHABLE), machines.fallen())
            }
        }
    }

    /** Depois de trocar de caminho com um espaço aberto: relê e volta ao mesmo espaço, se ele ainda existe. */
    fun reload(form: SpaceForm): Session {
        val loaded = load(form.spaces)
        val spaces = (loaded as? Session.Spaces)?.form ?: return loaded
        val folder = spaces.folders.firstOrNull { item -> item.sameSpace(form.folder) }
        if (spaces.phase != SpacesForm.Phase.Ready || folder == null) {
            return loaded
        }
        return Session.Space(SpaceForm(spaces, folder), loaded.sheet)
    }

    fun enter(
        form: SpacesForm,
        folder: Folder,
    ): Session = Session.Space(SpaceForm(form.copy(refreshing = false), folder))

    fun leave(form: SpaceForm): Session = Session.Spaces(form.spaces)

    fun create(form: SpaceForm): Session =
        if (form.folder.dirs.size > 1) {
            Session.Space(form.copy(starting = 0))
        } else {
            Session.Conversation(ConversationForm.fresh(form, form.folder.name))
        }

    fun startAt(form: SpaceForm): Session {
        val choice = form.starting?.let(form.choices::getOrNull) ?: return Session.Space(form)
        return Session.Conversation(ConversationForm.fresh(form.copy(starting = null), choice.folder))
    }

    fun open(
        form: SpaceForm,
        conversation: Conversation,
    ): Session = Session.Conversation(ConversationForm.opened(form, conversation))
}
