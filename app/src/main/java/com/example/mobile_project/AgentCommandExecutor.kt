package com.example.mobile_project

data class AgentResult(val action: String, val contact: Contact? = null, val message: String = "")

class AgentCommandExecutor(private val contactDao: ContactDao) {
    private val validator = ContactValidator()

    suspend fun execute(command: AgentCommand): AgentResult {
        return when (command.type) {
            "ADD" -> addContact(command)
            "FAV" -> setFavorite(command)
            "DELETE" -> findContact(command, "CONFIRM_DELETE")
            "OPEN", "CALL", "SMS", "EMAIL" -> findContact(command, command.type)
            "FILTER", "FILL" -> AgentResult(command.type)
            else -> AgentResult("NONE")
        }
    }

    suspend fun confirmDelete(contact: Contact) {
        contactDao.deleteContact(contact)
    }

    private suspend fun addContact(command: AgentCommand): AgentResult {
        val name = command.params["name"] ?: ""
        val phone = validator.cleanPhone(command.params["phone"] ?: "")
        val email = command.params["email"] ?: ""
        if (!validator.isValidName(name) || !validator.isValidPhone(phone) || !validator.isValidEmail(email)) {
            return AgentResult("TOAST", message = "Could not add: invalid name, phone or email")
        }
        val contact = Contact(
            name = name,
            phone = phone,
            email = email,
            isFavorite = command.params["fav"] == "1"
        )
        contactDao.insertContact(contact)
        return AgentResult("TOAST", contact, "Contact added: $name")
    }

    private suspend fun setFavorite(command: AgentCommand): AgentResult {
        val contact = getContact(command) ?: return AgentResult("TOAST", message = "Contact not found")
        val isFavorite = command.params["value"] == "1"
        contactDao.updateContact(contact.copy(isFavorite = isFavorite))
        val text = if (isFavorite) "Added to favorites" else "Removed from favorites"
        return AgentResult("TOAST", contact, "$text: ${contact.name}")
    }

    private suspend fun findContact(command: AgentCommand, action: String): AgentResult {
        val contact = getContact(command) ?: return AgentResult("TOAST", message = "Contact not found")
        return AgentResult(action, contact)
    }

    private suspend fun getContact(command: AgentCommand): Contact? {
        val id = command.params["id"]?.toIntOrNull() ?: return null
        return contactDao.getContactById(id)
    }
}
