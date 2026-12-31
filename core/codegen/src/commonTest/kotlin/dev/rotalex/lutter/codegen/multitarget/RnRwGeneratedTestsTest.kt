package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.reactnative.ReactNativeBackend
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnOptions
import dev.rotalex.lutter.codegen.multitarget.reactweb.ReactWebBackend
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwOptions
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for the Jest and Vitest suites both backends generate.
 */
class RnRwGeneratedTestsTest {
    /**
     * React Native generates a Testing Library suite per screen.
     */
    @Test
    fun reactNativeGeneratedSuite() {
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.everyKindDocument(),
            )
        val paths = RnRwTestFixtures.paths(result)
        assertTrue("__tests__/HomeScreen.test.tsx" in paths)
        assertTrue("__tests__/ProfileCard.test.tsx" in paths)
        assertTrue("jest.config.js" in paths)
        assertTrue("jest.setup.js" in paths)
        val suite =
            RnRwTestFixtures.fileContent(
                result,
                "__tests__/HomeScreen.test.tsx",
            )
        assertTrue(suite.contains("@testing-library/react-native"))
        assertTrue(suite.contains("renders without crashing"))
        assertTrue(suite.contains("getByText('Hello world')"))
        assertTrue(suite.contains("getByLabelText('Create item')"))
        assertTrue(suite.contains("getByPlaceholderText('you@example.com')"))
        assertTrue(suite.contains("fireEvent.press"))
        assertTrue(suite.contains("toHaveBeenCalledTimes(1)"))
        val setup = RnRwTestFixtures.fileContent(result, "jest.setup.js")
        assertTrue(setup.contains("react-native-vector-icons/MaterialIcons"))
        assertTrue(setup.contains("@react-native-community/slider"))
        val packageJson = RnRwTestFixtures.fileContent(result, "package.json")
        assertTrue(packageJson.contains("@testing-library/react-native"))
        assertTrue(packageJson.contains("\"test\": \"jest\""))
    }

    /**
     * Component suites pass sample props for required params.
     */
    @Test
    fun reactNativeComponentSuiteProps() {
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.everyKindDocument(),
            )
        val suite =
            RnRwTestFixtures.fileContent(
                result,
                "__tests__/ProfileCard.test.tsx",
            )
        assertTrue(suite.contains("title={'Sample Title'}"))
        assertTrue(suite.contains("tags={[]}"))
    }

    /**
     * React web generates a Vitest suite querying by role and label.
     */
    @Test
    fun reactWebGeneratedSuite() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.everyKindDocument(),
            )
        val paths = RnRwTestFixtures.paths(result)
        assertTrue("src/screens/__tests__/HomeScreen.test.tsx" in paths)
        assertTrue("src/components/__tests__/ProfileCard.test.tsx" in paths)
        assertTrue("src/test/setup.ts" in paths)
        val suite =
            RnRwTestFixtures.fileContent(
                result,
                "src/screens/__tests__/HomeScreen.test.tsx",
            )
        assertTrue(suite.contains("@testing-library/react"))
        assertTrue(suite.contains("from 'vitest'"))
        assertTrue(suite.contains("getByRole('heading'"))
        assertTrue(suite.contains("getByLabelText('Email')"))
        assertTrue(suite.contains("getByAltText('A cat')"))
        assertTrue(suite.contains("userEvent.setup()"))
        assertTrue(suite.contains("toHaveBeenCalledTimes(1)"))
        val vite = RnRwTestFixtures.fileContent(result, "vite.config.ts")
        assertTrue(vite.contains("environment: 'jsdom'"))
        assertTrue(vite.contains("setupFiles: ['./src/test/setup.ts']"))
        val packageJson = RnRwTestFixtures.fileContent(result, "package.json")
        assertTrue(packageJson.contains("\"test\": \"vitest run\""))
        assertTrue(packageJson.contains("@testing-library/user-event"))
    }

    /**
     * Router screens render inside a MemoryRouter in generated tests.
     */
    @Test
    fun reactWebRouterWrapper() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.multiScreenDocument(),
            )
        val suite =
            RnRwTestFixtures.fileContent(
                result,
                "src/screens/__tests__/HomeScreen.test.tsx",
            )
        assertTrue(suite.contains("MemoryRouter"))
    }

    /**
     * Generated tests can be disabled in both backends.
     */
    @Test
    fun generatedTestsOptOut() {
        val document = RnRwTestFixtures.multiScreenDocument()
        val rn =
            ReactNativeBackend(
                RnOptions(includeGeneratedTests = false),
            ).generate(document)
        assertFalse(RnRwTestFixtures.paths(rn).any { it.contains("__tests__") })
        assertFalse("jest.config.js" in RnRwTestFixtures.paths(rn))
        val rw =
            ReactWebBackend(
                RwOptions(includeGeneratedTests = false),
            ).generate(document)
        assertFalse(RnRwTestFixtures.paths(rw).any { it.contains("__tests__") })
        assertFalse("src/test/setup.ts" in RnRwTestFixtures.paths(rw))
    }
}
