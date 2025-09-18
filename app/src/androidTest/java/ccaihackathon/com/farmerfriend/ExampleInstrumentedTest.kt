package ccaihackathon.com.farmerfriend // Your package name might be different

import androidx.test.platform.app.InstrumentationRegistry // Updated import
import androidx.test.ext.junit.runners.AndroidJUnit4 // Updated import

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext // Updated API
        assertEquals("devilstudio.com.farmerfriend", appContext.packageName) // Ensure this matches your applicationId in build.gradle
    }
}
