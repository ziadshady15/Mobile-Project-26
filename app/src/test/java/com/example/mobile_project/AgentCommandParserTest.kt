package com.example.mobile_project

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

// JUnit tests for the "Reply||COMMAND" protocol (Lab 06)
class AgentCommandParserTest {
    private lateinit var parser: AgentCommandParser

    @Before
    fun setUp() {
        parser = AgentCommandParser()
    }

    @Test
    fun `reply without command has no command`() {
        val reply = parser.parse("Hello! How can I help you?")
        assertEquals("Hello! How can I help you?", reply.text)
        assertNull(reply.command)
    }

    @Test
    fun `command text is hidden from the user`() {
        val reply = parser.parse("Added Ahmed.||ADD;name=Ahmed;phone=01012345678;email=;fav=1")
        assertEquals("Added Ahmed.", reply.text)
        assertFalse(reply.text.contains("||"))
        assertFalse(reply.text.contains("ADD"))
    }

    @Test
    fun `ADD command with all fields`() {
        val command = parser.parse("Done||ADD;name=Ahmed Ali;phone=01012345678;email=a@b.com;fav=1").command
        assertNotNull(command)
        assertEquals("ADD", command!!.type)
        assertEquals("Ahmed Ali", command.params["name"])
        assertEquals("01012345678", command.params["phone"])
        assertEquals("a@b.com", command.params["email"])
        assertEquals("1", command.params["fav"])
    }

    @Test
    fun `ADD command with empty email`() {
        val command = parser.parse("Ok||ADD;name=Mona;phone=01198765432;email=;fav=0").command!!
        assertEquals("", command.params["email"])
    }

    @Test
    fun `DELETE command`() {
        val command = parser.parse("Are you sure?||DELETE;id=5").command!!
        assertEquals("DELETE", command.type)
        assertEquals("5", command.params["id"])
    }

    @Test
    fun `FAV command`() {
        val command = parser.parse("Done||FAV;id=5;value=1").command!!
        assertEquals("FAV", command.type)
        assertEquals("5", command.params["id"])
        assertEquals("1", command.params["value"])
    }

    @Test
    fun `FILTER command keys are lowercase`() {
        val command = parser.parse("Here they are||FILTER;query=010;favOnly=1").command!!
        assertEquals("FILTER", command.type)
        assertEquals("010", command.params["query"])
        assertEquals("1", command.params["favonly"])
    }

    @Test
    fun `OPEN and CALL commands`() {
        assertEquals("OPEN", parser.parse("Opening||OPEN;id=3").command!!.type)
        assertEquals("CALL", parser.parse("Calling||CALL;id=3").command!!.type)
    }

    @Test
    fun `SMS command keeps spaces in the body`() {
        val command = parser.parse("Sending||SMS;id=2;body=I'm late").command!!
        assertEquals("SMS", command.type)
        assertEquals("I'm late", command.params["body"])
    }

    @Test
    fun `EMAIL command`() {
        val command = parser.parse("Opening email||EMAIL;id=2;subject=Meeting").command!!
        assertEquals("EMAIL", command.type)
        assertEquals("Meeting", command.params["subject"])
    }

    @Test
    fun `FILL command`() {
        val command = parser.parse("Check the form||FILL;name=Omar;phone=01234567890;email=omar@x.com").command!!
        assertEquals("FILL", command.type)
        assertEquals("Omar", command.params["name"])
    }

    @Test
    fun `color command is not supported`() {
        val reply = parser.parse("I changed it||Color=BLUE")
        assertEquals("I changed it", reply.text)
        assertNull(reply.command)
    }

    @Test
    fun `extra spaces are trimmed`() {
        val reply = parser.parse("  Done  ||  fav ; id = 5 ; value = 1  ")
        assertEquals("Done", reply.text)
        assertEquals("FAV", reply.command!!.type)
        assertEquals("5", reply.command!!.params["id"])
        assertEquals("1", reply.command!!.params["value"])
    }

    @Test
    fun `unknown command is ignored but still hidden`() {
        val reply = parser.parse("Sure||DANCE;id=1")
        assertEquals("Sure", reply.text)
        assertNull(reply.command)
    }

    @Test
    fun `malformed command parts are skipped`() {
        val command = parser.parse("Ok||DELETE;5;id=7").command!!
        assertEquals("7", command.params["id"])
        assertEquals(1, command.params.size)
    }

    @Test
    fun `empty command after separator`() {
        val reply = parser.parse("Hello||")
        assertEquals("Hello", reply.text)
        assertNull(reply.command)
    }

}
