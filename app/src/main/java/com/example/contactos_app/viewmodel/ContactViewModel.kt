package com.example.contactos_app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactos_app.data.ContactRepository
import com.example.contactos_app.data.database.ContactDatabase
import com.example.contactos_app.data.entity.Contact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ContactRepository
    val allContacts: StateFlow<List<Contact>>

    private val _selectedContact = MutableStateFlow<Contact?>(null)
    val selectedContact: StateFlow<Contact?> = _selectedContact.asStateFlow()

    init {
        val dao = ContactDatabase.getDatabase(application).contactDao()
        repository = ContactRepository(dao)
        val contactsFlow = MutableStateFlow<List<Contact>>(emptyList())
        allContacts = contactsFlow.asStateFlow()
        viewModelScope.launch {
            repository.allContacts.collect { contacts ->
                contactsFlow.value = contacts
            }
        }
    }

    fun loadContact(id: Int) {
        viewModelScope.launch {
            _selectedContact.value = repository.getContactById(id)
        }
    }

    fun insertContact(contact: Contact) {
        viewModelScope.launch {
            repository.insertContact(contact)
        }
    }

    fun updateContact(contact: Contact) {
        viewModelScope.launch {
            repository.updateContact(contact)
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }

    fun clearSelectedContact() {
        _selectedContact.value = null
    }
}
