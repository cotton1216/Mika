package com.xxt.zl.ai.ruyiremote.ui

import com.xxt.zl.ai.ruyiremote.auth.SignInFailure
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class SignInMessageTest {
    @Test
    fun `relay without account sign in directs user to pairing code`() {
        val message = describeSignIn(SignInFailure.Rejected, "relay_not_configured")
        assertTrue(message.contains("配对码"))
        assertFalse(message.contains("账号密码"))
    }
}
