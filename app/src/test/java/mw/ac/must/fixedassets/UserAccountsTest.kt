package mw.ac.must.fixedassets

import mw.ac.must.fixedassets.data.Role
import mw.ac.must.fixedassets.data.SignInResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserAccountsTest {

    private fun signedInAdmin() = AppViewModel().apply { assertNull(signIn("MUST001", "audit123")) }

    @Test
    fun adminCanCreateAccountThatCanSignIn() {
        val vm = signedInAdmin()
        assertTrue(vm.isAdmin)
        vm.startNewUser()
        vm.userDraft.apply {
            name = "  Grace   Mwale "
            staffId = "must010"
            password = "secret1"
            role = Role.Staff
        }
        vm.saveUser()

        val created = vm.accounts.first { it.staffId == "MUST010" }
        assertEquals("Grace Mwale", created.user.name)
        assertEquals("Tamani Chinyengo", created.createdBy)

        vm.signOut()
        assertNull(vm.signIn("must010", "secret1"))
        assertFalse(vm.isAdmin)
    }

    @Test
    fun duplicateStaffIdAndShortPasswordAreRejected() {
        val vm = signedInAdmin()
        val before = vm.accounts.size
        vm.startNewUser()
        vm.userDraft.apply {
            name = "Someone"
            staffId = "MUST002"
            password = "123"
        }
        vm.saveUser()
        assertEquals(before, vm.accounts.size)
        assertNotNull(vm.userDraft.staffIdError)
        assertNotNull(vm.userDraft.passwordError)
    }

    @Test
    fun turnedOffAccountCannotSignInAndBlankPasswordKeepsOldOne() {
        val vm = signedInAdmin()
        vm.startEditUser("MUST002")
        vm.userDraft.active = false
        vm.saveUser()

        vm.signOut()
        assertEquals("This account has been turned off. Contact the asset office.", vm.signIn("MUST002", "staff123"))
    }

    @Test
    fun adminCannotDemoteOrTurnOffThemselves() {
        val vm = signedInAdmin()
        vm.startEditUser("MUST001")
        assertTrue(vm.isEditingSelf)
        vm.userDraft.role = Role.Staff
        vm.userDraft.active = false
        vm.saveUser()

        val me = vm.accounts.first { it.staffId == "MUST001" }
        assertEquals(Role.Admin, me.user.role)
        assertTrue(me.active)
    }

    @Test
    fun staffCannotOpenUserManagement() {
        val vm = AppViewModel()
        assertNull(vm.signIn("MUST002", "staff123"))
        vm.openManageUsers()
        vm.startNewUser()
        assertEquals(Screen.Home, vm.currentScreen)
    }

    @Test
    fun wrongPasswordIsReported() {
        val auth = mw.ac.must.fixedassets.data.InMemoryAuthService()
        assertEquals(SignInResult.WrongCredentials, auth.signIn("MUST001", "nope"))
    }
}
