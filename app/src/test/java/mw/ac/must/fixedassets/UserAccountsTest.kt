package mw.ac.must.fixedassets

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mw.ac.must.fixedassets.data.AccountRequest
import mw.ac.must.fixedassets.data.AppError
import mw.ac.must.fixedassets.data.AssetCodes
import mw.ac.must.fixedassets.data.InMemoryAssetRepository
import mw.ac.must.fixedassets.data.InMemoryAuthService
import mw.ac.must.fixedassets.data.Lookup
import mw.ac.must.fixedassets.data.Role
import mw.ac.must.fixedassets.data.SignInResult
import mw.ac.must.fixedassets.data.StaffUser
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserAccountsTest {

    private var now = 1_000_000L

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newVm() = AppViewModel(InMemoryAssetRepository(), InMemoryAuthService(), clock = { now })

    private fun signedInAdmin() = newVm().apply {
        signIn("MUST001", "audit123")
        assertNotNull(user)
    }

    @Test
    fun adminCanCreateAccountThatCanSignIn() {
        val vm = signedInAdmin()
        assertTrue(vm.isAdmin)
        vm.openManageUsers()
        vm.startNewUser()
        vm.userDraft.apply {
            name = "  Grace   Mwale "
            staffId = "must010"
            password = "secret12"
            role = Role.Staff
        }
        vm.saveUser()

        val created = vm.accounts.first { it.staffId == "MUST010" }
        assertEquals("Grace Mwale", created.user.name)
        assertEquals("Tamani Chinyengo", created.createdBy)
        assertEquals("", vm.userDraft.password)

        vm.signOut()
        vm.signIn("must010", "secret12")
        assertEquals("Grace Mwale", vm.user?.name)
        assertFalse(vm.isAdmin)
    }

    @Test
    fun duplicateStaffIdAndShortPasswordAreRejected() {
        val vm = signedInAdmin()
        vm.openManageUsers()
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
    fun turnedOffAccountCannotSignIn() {
        val vm = signedInAdmin()
        vm.openManageUsers()
        vm.startEditUser("MUST002")
        vm.userDraft.active = false
        vm.saveUser()

        vm.signOut()
        vm.signIn("MUST002", "staff123")
        assertNull(vm.user)
        assertEquals("This account has been turned off. Contact the asset office.", vm.signInError)
    }

    @Test
    fun adminCannotDemoteOrTurnOffThemselves() {
        val vm = signedInAdmin()
        vm.openManageUsers()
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
        val vm = newVm()
        vm.signIn("MUST002", "staff123")
        vm.openManageUsers()
        vm.startNewUser()
        assertEquals(Screen.Home, vm.currentScreen)
    }

    @Test
    fun serviceRefusesAccountChangesFromNonAdmins() = runTest {
        val auth = InMemoryAuthService()
        val staff = StaffUser("MUST002", "Chikondi Banda", Role.Staff)
        val result = runCatching { auth.createAccount(AccountRequest("X1", "X", Role.Admin, true, "password1"), staff) }
        assertTrue(result.exceptionOrNull() is AppError.Forbidden)
    }

    @Test
    fun wrongPasswordIsReportedAndRepeatedFailuresLockSignIn() {
        val vm = newVm()
        repeat(AppViewModel.MAX_FAILED_SIGN_INS) { vm.signIn("MUST001", "nope") }
        assertTrue(vm.signInError!!.startsWith("Too many wrong attempts"))

        // Even the right password is refused during the lockout...
        vm.signIn("MUST001", "audit123")
        assertNull(vm.user)

        // ...and works once it has passed.
        now += AppViewModel.LOCKOUT_MS
        vm.signIn("MUST001", "audit123")
        assertNotNull(vm.user)
    }

    @Test
    fun wrongPasswordResult() = runTest {
        assertEquals(SignInResult.WrongCredentials, InMemoryAuthService().signIn("MUST001", "nope"))
    }

    @Test
    fun phoneLeftAloneIsSignedOut() {
        val vm = signedInAdmin()
        vm.onAppBackgrounded()
        now += AppViewModel.IDLE_TIMEOUT_MS
        vm.onAppForegrounded()
        assertNull(vm.user)
        assertEquals(Screen.Welcome, vm.currentScreen)
    }

    @Test
    fun shortBreakKeepsYouSignedIn() {
        val vm = signedInAdmin()
        vm.onAppBackgrounded()
        now += 60_000
        vm.onAppForegrounded()
        assertNotNull(vm.user)
    }

    @Test
    fun auditAndRegisterFlow() = runTest {
        val vm = signedInAdmin()
        val found = vm.lookUp(" fa-000118 ")
        assertTrue(found is Lookup.Found)
        val asset = (found as Lookup.Found).asset
        vm.showAsset(asset)
        vm.confirmPresent(asset)
        val shown = (vm.currentScreen as Screen.AssetFound).asset
        assertEquals("Tamani Chinyengo", shown.lastAuditedBy)

        assertTrue(vm.lookUp("FA-999999") is Lookup.NotFound)

        vm.draft.selectCategory("ICT Equipment")
        vm.draft.selectSite("Ndata Campus – Thyolo")
        vm.draft.building = "Clinic"
        vm.draft.department = "ICT"
        vm.registerDraft("fa-000232")
        assertEquals(Screen.Home, vm.currentScreen)
        assertTrue(vm.lookUp("FA-000232") is Lookup.Found)
    }

    @Test
    fun registeringATakenTagIsRefused() {
        val vm = signedInAdmin()
        vm.draft.selectCategory("Furniture")
        vm.draft.selectSite("Ndata Campus – Thyolo")
        vm.draft.building = "Library"
        vm.draft.department = "Library"
        var taken = false
        vm.registerDraft("FA-000231") { taken = true }
        assertTrue(taken)
        assertNotNull(vm.message)
    }

    @Test
    fun oddScannedValuesAreNotSentAsTags() = runTest {
        val vm = signedInAdmin()
        assertTrue(vm.lookUp("https://evil.example/?x=1") is Lookup.Failed)
        assertTrue(vm.lookUp("A".repeat(AssetCodes.MAX_LENGTH + 1)) is Lookup.Failed)
        assertTrue(vm.lookUp("   ") is Lookup.Failed)
        assertEquals("FA-000118", AssetCodes.normalize(" fa-000118 "))
    }

    @Test
    fun accountRequestNeverPrintsThePassword() {
        val text = AccountRequest("MUST9", "A", Role.Staff, true, "topsecret").toString()
        assertFalse(text.contains("topsecret"))
    }
}
