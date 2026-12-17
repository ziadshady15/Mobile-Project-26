package com.example.mobile_project

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any


class AgentCommandExecutorTest {
    @Mock
    lateinit var mockDao: ContactDao

    private lateinit var executor: AgentCommandExecutor
    private val ahmed = Contact(id = 5, name = "Ahmed Ali", phone = "01012345678", email = "", isFavorite = false)//dummy data

    @Before
    fun setUp() {
        // Initialize mocks before each test
        MockitoAnnotations.openMocks(this)
        // Inject the mock into the executor
        executor = AgentCommandExecutor(mockDao)
    }

    @Test
    fun `ADD inserts the right contact`() = runBlocking<Unit> {
        val command = AgentCommand("ADD", mapOf("name" to "Mona", "phone" to "011 9876 5432", "email" to "", "fav" to "1"))
        val result = executor.execute(command)
        assertEquals("TOAST", result.action)
        // byt2kd en insertcontact() etnfzt mara wahda bel data el sah
        verify(mockDao, times(1)).insertContact(Contact(name = "Mona", phone = "01198765432", email = "", isFavorite = true))
    }

    @Test
    fun `ADD with invalid phone does not insert`() = runBlocking<Unit> {
        val command = AgentCommand("ADD", mapOf("name" to "Mona", "phone" to "123"))
        val result = executor.execute(command)
        assertEquals("TOAST", result.action)
        verify(mockDao, never()).insertContact(any())
    }

    @Test
    fun `FAV updates the favorite flag`() = runBlocking<Unit> {
        `when`(mockDao.getContactById(5)).thenReturn(ahmed)
        executor.execute(AgentCommand("FAV", mapOf("id" to "5", "value" to "1")))
        verify(mockDao, times(1)).updateContact(ahmed.copy(isFavorite = true))
    }

    @Test
    fun `FAV for a missing contact does not update`() = runBlocking<Unit> {
        `when`(mockDao.getContactById(99)).thenReturn(null)
        val result = executor.execute(AgentCommand("FAV", mapOf("id" to "99", "value" to "1")))
        assertEquals("Contact not found", result.message)
        verify(mockDao, never()).updateContact(any())
    }

    @Test
    fun `DELETE does not delete before confirmation`() = runBlocking<Unit> {
        `when`(mockDao.getContactById(5)).thenReturn(ahmed)
        val result = executor.execute(AgentCommand("DELETE", mapOf("id" to "5")))
        // the screen must ask the user first
        assertEquals("CONFIRM_DELETE", result.action)
        assertEquals(ahmed, result.contact)
        verify(mockDao, never()).deleteContact(any())
    }

    @Test
    fun `confirmDelete deletes the contact`() = runBlocking<Unit> {
        executor.confirmDelete(ahmed)
        verify(mockDao, times(1)).deleteContact(ahmed)
    }

    @Test
    fun `CALL returns the contact to call`() = runBlocking<Unit> {
        `when`(mockDao.getContactById(5)).thenReturn(ahmed)
        val result = executor.execute(AgentCommand("CALL", mapOf("id" to "5")))
        assertEquals("CALL", result.action)
        assertEquals("01012345678", result.contact!!.phone)
    }

    @Test
    fun `FILTER does not use the database`() = runBlocking<Unit> {
        val result = executor.execute(AgentCommand("FILTER", mapOf("query" to "010")))
        assertEquals("FILTER", result.action)
        verifyNoInteractions(mockDao)
    }
}