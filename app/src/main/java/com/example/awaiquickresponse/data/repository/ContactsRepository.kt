package com.example.awaiquickresponse.data.repository

import com.example.awaiquickresponse.data.local.ContactDao
import com.example.awaiquickresponse.data.local.ContactEntity
import com.example.awaiquickresponse.domain.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ContactsRepository(private val contactDao: ContactDao) {

    /** get emergency contacts **/
    fun getEmergencyContacts(): Flow<List<Contact>> =
        contactDao.getEmergencyContacts()
            .map { entityList -> entityList.map { it.toContact()} }

    /** get all contacts **/
    fun getAllContacts(): Flow<List<Contact>> =
        contactDao.getAllContacts()
            .map { entityList -> entityList.map { it.toContact()} }

    /** add new contact **/
    suspend fun addContact(contact: Contact) {
        contactDao.insertContact(contact.toEntity())
    }

    /** update a contact **/
    suspend fun updateContact(contact: Contact) {
        contactDao.updateContact(contact.toEntity())
    }

    /** delete a contact **/
    suspend fun deleteContact(contact: Contact) {
        contactDao.deleteContact(contact.toEntity())
    }

    /** converts contactEntity to contact **/
    private fun ContactEntity.toContact(): Contact = Contact (
        id = this.id,
        firstName = this.firstName,
        middleName = this.middleName,
        lastName = this.lastName,
        relationship = this.relationship,
        appointed = this.appointed,
        emergencyContact = this.emergencyContact,
        numbers = this.numbers
    )

    /** converts contact to contactEntity **/
    private fun Contact.toEntity(): ContactEntity = ContactEntity (
        id = this.id,
        firstName = this.firstName,
        middleName = this.middleName,
        lastName = this.lastName,
        relationship = this.relationship,
        appointed = this.appointed,
        emergencyContact = this.emergencyContact,
        numbers = this.numbers
    )

}