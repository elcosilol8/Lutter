package dev.rotalex.lutter.analysis.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Catalog integrity tests: every kind profile, metric definition and
 * accessibility or performance rule is present, mapped and applicable.
 */
class DeepCatalogTest {
    @Test
    fun kindProfileColumn() {
        val profile = DeepKindProfiles.profile("Column")
        assertEquals("LAYOUT", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileRow() {
        val profile = DeepKindProfiles.profile("Row")
        assertEquals("LAYOUT", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileBox() {
        val profile = DeepKindProfiles.profile("Box")
        assertEquals("LAYOUT", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileText() {
        val profile = DeepKindProfiles.profile("Text")
        assertEquals("CONTENT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileButton() {
        val profile = DeepKindProfiles.profile("Button")
        assertEquals("INPUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileImage() {
        val profile = DeepKindProfiles.profile("Image")
        assertEquals("CONTENT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileIcon() {
        val profile = DeepKindProfiles.profile("Icon")
        assertEquals("CONTENT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileTextField() {
        val profile = DeepKindProfiles.profile("TextField")
        assertEquals("INPUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileSwitch() {
        val profile = DeepKindProfiles.profile("Switch")
        assertEquals("INPUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileCheckbox() {
        val profile = DeepKindProfiles.profile("Checkbox")
        assertEquals("INPUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileSlider() {
        val profile = DeepKindProfiles.profile("Slider")
        assertEquals("INPUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileCard() {
        val profile = DeepKindProfiles.profile("Card")
        assertEquals("SURFACE", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileList() {
        val profile = DeepKindProfiles.profile("List")
        assertEquals("COLLECTION", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileListItem() {
        val profile = DeepKindProfiles.profile("ListItem")
        assertEquals("COLLECTION", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileTopBar() {
        val profile = DeepKindProfiles.profile("TopBar")
        assertEquals("NAVIGATION", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileBottomBar() {
        val profile = DeepKindProfiles.profile("BottomBar")
        assertEquals("NAVIGATION", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileTabs() {
        val profile = DeepKindProfiles.profile("Tabs")
        assertEquals("NAVIGATION", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileChip() {
        val profile = DeepKindProfiles.profile("Chip")
        assertEquals("INPUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileFab() {
        val profile = DeepKindProfiles.profile("Fab")
        assertEquals("INPUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(true, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileDialog() {
        val profile = DeepKindProfiles.profile("Dialog")
        assertEquals("OVERLAY", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileSpacer() {
        val profile = DeepKindProfiles.profile("Spacer")
        assertEquals("LAYOUT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileDivider() {
        val profile = DeepKindProfiles.profile("Divider")
        assertEquals("CONTENT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileProgress() {
        val profile = DeepKindProfiles.profile("Progress")
        assertEquals("FEEDBACK", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileAvatar() {
        val profile = DeepKindProfiles.profile("Avatar")
        assertEquals("CONTENT", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileBadge() {
        val profile = DeepKindProfiles.profile("Badge")
        assertEquals("FEEDBACK", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileScaffold() {
        val profile = DeepKindProfiles.profile("Scaffold")
        assertEquals("SURFACE", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileScroll() {
        val profile = DeepKindProfiles.profile("Scroll")
        assertEquals("COLLECTION", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileGrid() {
        val profile = DeepKindProfiles.profile("Grid")
        assertEquals("COLLECTION", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileComponentInstance() {
        val profile = DeepKindProfiles.profile("ComponentInstance")
        assertEquals("COMPOSITION", profile.category)
        assertEquals(false, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileConditional() {
        val profile = DeepKindProfiles.profile("Conditional")
        assertEquals("LOGIC", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun kindProfileRepeat() {
        val profile = DeepKindProfiles.profile("Repeat")
        assertEquals("LOGIC", profile.category)
        assertEquals(true, profile.isContainer)
        assertEquals(false, profile.isInteractive)
        assertTrue(profile.totalCost > 0)
    }

    @Test
    fun metricNodeCount() {
        val spec = DeepMetricCatalog.spec("node-count")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("nodes" to 7.0))))
    }

    @Test
    fun metricMaxDepth() {
        val spec = DeepMetricCatalog.spec("max-depth")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("maxDepth" to 7.0))))
    }

    @Test
    fun metricMeanDepth() {
        val spec = DeepMetricCatalog.spec("mean-depth")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("depthSum" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricBranchingFactor() {
        val spec = DeepMetricCatalog.spec("branching-factor")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("edges" to 10.0, "containers" to 5.0))))
    }

    @Test
    fun metricMaxFanout() {
        val spec = DeepMetricCatalog.spec("max-fanout")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("maxFanout" to 7.0))))
    }

    @Test
    fun metricLeafRatio() {
        val spec = DeepMetricCatalog.spec("leaf-ratio")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("leaves" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricContainerRatio() {
        val spec = DeepMetricCatalog.spec("container-ratio")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("containers" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricInteractiveDensity() {
        val spec = DeepMetricCatalog.spec("interactive-density")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("interactive" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricTextDensity() {
        val spec = DeepMetricCatalog.spec("text-density")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("textNodes" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricPropDensity() {
        val spec = DeepMetricCatalog.spec("prop-density")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("props" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricBindingDensity() {
        val spec = DeepMetricCatalog.spec("binding-density")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("bindings" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricBindingCount() {
        val spec = DeepMetricCatalog.spec("binding-count")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("bindings" to 7.0))))
    }

    @Test
    fun metricDistinctBindingRoots() {
        val spec = DeepMetricCatalog.spec("distinct-binding-roots")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("bindingRoots" to 7.0))))
    }

    @Test
    fun metricConditionalCount() {
        val spec = DeepMetricCatalog.spec("conditional-count")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("conditionals" to 7.0))))
    }

    @Test
    fun metricRepeatCount() {
        val spec = DeepMetricCatalog.spec("repeat-count")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("repeats" to 7.0))))
    }

    @Test
    fun metricCyclomatic() {
        val spec = DeepMetricCatalog.spec("cyclomatic")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("cyclomatic" to 7.0))))
    }

    @Test
    fun metricComponentInstances() {
        val spec = DeepMetricCatalog.spec("component-instances")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("instances" to 7.0))))
    }

    @Test
    fun metricDistinctKinds() {
        val spec = DeepMetricCatalog.spec("distinct-kinds")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("distinctKinds" to 7.0))))
    }

    @Test
    fun metricKindEntropy() {
        val spec = DeepMetricCatalog.spec("kind-entropy")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("kindEntropy" to 7.0))))
    }

    @Test
    fun metricTokenRefs() {
        val spec = DeepMetricCatalog.spec("token-refs")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("tokenRefs" to 7.0))))
    }

    @Test
    fun metricHardcodedColors() {
        val spec = DeepMetricCatalog.spec("hardcoded-colors")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("hardcodedColors" to 7.0))))
    }

    @Test
    fun metricHardcodedText() {
        val spec = DeepMetricCatalog.spec("hardcoded-text")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("hardcodedText" to 7.0))))
    }

    @Test
    fun metricMagicNumbers() {
        val spec = DeepMetricCatalog.spec("magic-numbers")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("magicNumbers" to 7.0))))
    }

    @Test
    fun metricPaintCost() {
        val spec = DeepMetricCatalog.spec("paint-cost")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("paintCost" to 7.0))))
    }

    @Test
    fun metricLayoutCost() {
        val spec = DeepMetricCatalog.spec("layout-cost")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("layoutCost" to 7.0))))
    }

    @Test
    fun metricCostPerNode() {
        val spec = DeepMetricCatalog.spec("cost-per-node")
        assertNotNull(spec)
        assertEquals(2.0, spec.evaluate(DeepRawStats(mapOf("totalCost" to 10.0, "nodes" to 5.0))))
    }

    @Test
    fun metricShadowNodes() {
        val spec = DeepMetricCatalog.spec("shadow-nodes")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("shadowNodes" to 7.0))))
    }

    @Test
    fun metricImageNodes() {
        val spec = DeepMetricCatalog.spec("image-nodes")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("images" to 7.0))))
    }

    @Test
    fun metricScrollRegions() {
        val spec = DeepMetricCatalog.spec("scroll-regions")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("scrolls" to 7.0))))
    }

    @Test
    fun metricOverlayNodes() {
        val spec = DeepMetricCatalog.spec("overlay-nodes")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("overlays" to 7.0))))
    }

    @Test
    fun metricSlotCount() {
        val spec = DeepMetricCatalog.spec("slot-count")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("slots" to 7.0))))
    }

    @Test
    fun metricEmptyContainers() {
        val spec = DeepMetricCatalog.spec("empty-containers")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("emptyContainers" to 7.0))))
    }

    @Test
    fun metricSingleChildChains() {
        val spec = DeepMetricCatalog.spec("single-child-chains")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("singleChild" to 7.0))))
    }

    @Test
    fun metricMaxTextLength() {
        val spec = DeepMetricCatalog.spec("max-text-length")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("maxTextLength" to 7.0))))
    }

    @Test
    fun metricTotalTextLength() {
        val spec = DeepMetricCatalog.spec("total-text-length")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("totalTextLength" to 7.0))))
    }

    @Test
    fun metricUnknownKinds() {
        val spec = DeepMetricCatalog.spec("unknown-kinds")
        assertNotNull(spec)
        assertEquals(7.0, spec.evaluate(DeepRawStats(mapOf("unknownKinds" to 7.0))))
    }

    @Test
    fun a11yRuleA11YButtonLabel() {
        val rule = DeepA11yRules.rule("a11y-button-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YIconButtonLabel() {
        val rule = DeepA11yRules.rule("a11y-icon-button-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Fab"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YImageAlt() {
        val rule = DeepA11yRules.rule("a11y-image-alt")
        assertNotNull(rule)
        assertEquals("1.1.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Image"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YInputLabel() {
        val rule = DeepA11yRules.rule("a11y-input-label")
        assertNotNull(rule)
        assertEquals("3.3.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("TextField"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YPlaceholderLabel() {
        val rule = DeepA11yRules.rule("a11y-placeholder-label")
        assertNotNull(rule)
        assertEquals("3.3.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("TextField"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YSwitchLabel() {
        val rule = DeepA11yRules.rule("a11y-switch-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Switch"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YCheckboxLabel() {
        val rule = DeepA11yRules.rule("a11y-checkbox-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Checkbox"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YSliderLabel() {
        val rule = DeepA11yRules.rule("a11y-slider-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Slider"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YSliderRange() {
        val rule = DeepA11yRules.rule("a11y-slider-range")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Slider"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YTouchTarget() {
        val rule = DeepA11yRules.rule("a11y-touch-target")
        assertNotNull(rule)
        assertEquals("2.5.8", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YTouchTargetMin() {
        val rule = DeepA11yRules.rule("a11y-touch-target-min")
        assertNotNull(rule)
        assertEquals("2.5.8", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YContrastText() {
        val rule = DeepA11yRules.rule("a11y-contrast-text")
        assertNotNull(rule)
        assertEquals("1.4.3", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YContrastLarge() {
        val rule = DeepA11yRules.rule("a11y-contrast-large")
        assertNotNull(rule)
        assertEquals("1.4.3", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YContrastEnhanced() {
        val rule = DeepA11yRules.rule("a11y-contrast-enhanced")
        assertNotNull(rule)
        assertEquals("1.4.6", rule.wcagCriterion)
        assertEquals("AAA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YNontextContrast() {
        val rule = DeepA11yRules.rule("a11y-nontext-contrast")
        assertNotNull(rule)
        assertEquals("1.4.11", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("TextField"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YSmallText() {
        val rule = DeepA11yRules.rule("a11y-small-text")
        assertNotNull(rule)
        assertEquals("1.4.4", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YTinyText() {
        val rule = DeepA11yRules.rule("a11y-tiny-text")
        assertNotNull(rule)
        assertEquals("1.4.4", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YHeadingOrder() {
        val rule = DeepA11yRules.rule("a11y-heading-order")
        assertNotNull(rule)
        assertEquals("1.3.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YSingleH1() {
        val rule = DeepA11yRules.rule("a11y-single-h1")
        assertNotNull(rule)
        assertEquals("1.3.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YFocusableStatic() {
        val rule = DeepA11yRules.rule("a11y-focusable-static")
        assertNotNull(rule)
        assertEquals("2.4.3", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YInteractiveFocus() {
        val rule = DeepA11yRules.rule("a11y-interactive-focus")
        assertNotNull(rule)
        assertEquals("2.1.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YColorOnly() {
        val rule = DeepA11yRules.rule("a11y-color-only")
        assertNotNull(rule)
        assertEquals("1.4.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Badge"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YEmptyLabel() {
        val rule = DeepA11yRules.rule("a11y-empty-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YLongLabel() {
        val rule = DeepA11yRules.rule("a11y-long-label")
        assertNotNull(rule)
        assertEquals("2.4.6", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YAllCaps() {
        val rule = DeepA11yRules.rule("a11y-all-caps")
        assertNotNull(rule)
        assertEquals("1.4.8", rule.wcagCriterion)
        assertEquals("AAA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YGenericLink() {
        val rule = DeepA11yRules.rule("a11y-generic-link")
        assertNotNull(rule)
        assertEquals("2.4.4", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YDialogLabel() {
        val rule = DeepA11yRules.rule("a11y-dialog-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Dialog"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YProgressLabel() {
        val rule = DeepA11yRules.rule("a11y-progress-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Progress"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YTabsLabel() {
        val rule = DeepA11yRules.rule("a11y-tabs-label")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Tabs"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YListLabel() {
        val rule = DeepA11yRules.rule("a11y-list-label")
        assertNotNull(rule)
        assertEquals("1.3.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("List"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YImageInButton() {
        val rule = DeepA11yRules.rule("a11y-image-in-button")
        assertNotNull(rule)
        assertEquals("1.1.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Image"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YNestedInteractive() {
        val rule = DeepA11yRules.rule("a11y-nested-interactive")
        assertNotNull(rule)
        assertEquals("4.1.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YDisabledContrast() {
        val rule = DeepA11yRules.rule("a11y-disabled-contrast")
        assertNotNull(rule)
        assertEquals("1.4.3", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YErrorIdentification() {
        val rule = DeepA11yRules.rule("a11y-error-identification")
        assertNotNull(rule)
        assertEquals("3.3.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("TextField"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YRequiredField() {
        val rule = DeepA11yRules.rule("a11y-required-field")
        assertNotNull(rule)
        assertEquals("3.3.2", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("TextField"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YAutocomplete() {
        val rule = DeepA11yRules.rule("a11y-autocomplete")
        assertNotNull(rule)
        assertEquals("1.3.5", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("TextField"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YMotion() {
        val rule = DeepA11yRules.rule("a11y-motion")
        assertNotNull(rule)
        assertEquals("2.3.3", rule.wcagCriterion)
        assertEquals("AAA", rule.level)
        assertTrue(rule.appliesTo("Progress"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YFlashing() {
        val rule = DeepA11yRules.rule("a11y-flashing")
        assertNotNull(rule)
        assertEquals("2.3.1", rule.wcagCriterion)
        assertEquals("A", rule.level)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YOrientation() {
        val rule = DeepA11yRules.rule("a11y-orientation")
        assertNotNull(rule)
        assertEquals("1.3.4", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Scaffold"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YReflow() {
        val rule = DeepA11yRules.rule("a11y-reflow")
        assertNotNull(rule)
        assertEquals("1.4.10", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Column"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YTextSpacing() {
        val rule = DeepA11yRules.rule("a11y-text-spacing")
        assertNotNull(rule)
        assertEquals("1.4.12", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YTargetSpacing() {
        val rule = DeepA11yRules.rule("a11y-target-spacing")
        assertNotNull(rule)
        assertEquals("2.5.8", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Button"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YConsistentName() {
        val rule = DeepA11yRules.rule("a11y-consistent-name")
        assertNotNull(rule)
        assertEquals("3.2.4", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Icon"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun a11yRuleA11YStatusMessage() {
        val rule = DeepA11yRules.rule("a11y-status-message")
        assertNotNull(rule)
        assertEquals("4.1.3", rule.wcagCriterion)
        assertEquals("AA", rule.level)
        assertTrue(rule.appliesTo("Badge"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfDeepNesting() {
        val rule = DeepPerfRules.rule("perf-deep-nesting")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfVeryDeepNesting() {
        val rule = DeepPerfRules.rule("perf-very-deep-nesting")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfSingleChildChain() {
        val rule = DeepPerfRules.rule("perf-single-child-chain")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Column"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfOverdrawLayers() {
        val rule = DeepPerfRules.rule("perf-overdraw-layers")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Box"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfOverdrawDeep() {
        val rule = DeepPerfRules.rule("perf-overdraw-deep")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Box"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfListNotVirtualized() {
        val rule = DeepPerfRules.rule("perf-list-not-virtualized")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Column"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfRepeatUnkeyed() {
        val rule = DeepPerfRules.rule("perf-repeat-unkeyed")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Repeat"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfGridColumns() {
        val rule = DeepPerfRules.rule("perf-grid-columns")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Grid"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfImageOversized() {
        val rule = DeepPerfRules.rule("perf-image-oversized")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Image"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfImageNoSize() {
        val rule = DeepPerfRules.rule("perf-image-no-size")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Image"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfElevationStack() {
        val rule = DeepPerfRules.rule("perf-elevation-stack")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Card"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfShadowBlur() {
        val rule = DeepPerfRules.rule("perf-shadow-blur")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Card"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfOpacityLayer() {
        val rule = DeepPerfRules.rule("perf-opacity-layer")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Box"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfClipLayer() {
        val rule = DeepPerfRules.rule("perf-clip-layer")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Box"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfScrollNested() {
        val rule = DeepPerfRules.rule("perf-scroll-nested")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Scroll"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfScrollEager() {
        val rule = DeepPerfRules.rule("perf-scroll-eager")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Scroll"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfScreenNodeBudget() {
        val rule = DeepPerfRules.rule("perf-screen-node-budget")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Scaffold"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfScreenCostBudget() {
        val rule = DeepPerfRules.rule("perf-screen-cost-budget")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Scaffold"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfUnstableProp() {
        val rule = DeepPerfRules.rule("perf-unstable-prop")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfBindingFanout() {
        val rule = DeepPerfRules.rule("perf-binding-fanout")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfTextMeasure() {
        val rule = DeepPerfRules.rule("perf-text-measure")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfAnimatedLayout() {
        val rule = DeepPerfRules.rule("perf-animated-layout")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfConditionalChurn() {
        val rule = DeepPerfRules.rule("perf-conditional-churn")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Conditional"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfComponentFanout() {
        val rule = DeepPerfRules.rule("perf-component-fanout")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("ComponentInstance"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfSpacerAbuse() {
        val rule = DeepPerfRules.rule("perf-spacer-abuse")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Spacer"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfDividerRun() {
        val rule = DeepPerfRules.rule("perf-divider-run")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Divider"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfBadgeOveruse() {
        val rule = DeepPerfRules.rule("perf-badge-overuse")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Badge"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfProgressIndeterminate() {
        val rule = DeepPerfRules.rule("perf-progress-indeterminate")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Progress"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfDialogStack() {
        val rule = DeepPerfRules.rule("perf-dialog-stack")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Dialog"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfTabContent() {
        val rule = DeepPerfRules.rule("perf-tab-content")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Tabs"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfChipRow() {
        val rule = DeepPerfRules.rule("perf-chip-row")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Row"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfAvatarImages() {
        val rule = DeepPerfRules.rule("perf-avatar-images")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Avatar"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfIconVariety() {
        val rule = DeepPerfRules.rule("perf-icon-variety")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Icon"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfFontVariety() {
        val rule = DeepPerfRules.rule("perf-font-variety")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Text"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfColorVariety() {
        val rule = DeepPerfRules.rule("perf-color-variety")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfRadiusVariety() {
        val rule = DeepPerfRules.rule("perf-radius-variety")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Card"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfPaddingVariety() {
        val rule = DeepPerfRules.rule("perf-padding-variety")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfAbsoluteOverlap() {
        val rule = DeepPerfRules.rule("perf-absolute-overlap")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Box"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfEmptySpacerSize() {
        val rule = DeepPerfRules.rule("perf-empty-spacer-size")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Spacer"))
        assertTrue(rule.remediation.isNotEmpty())
    }

    @Test
    fun perfRulePerfFillConflict() {
        val rule = DeepPerfRules.rule("perf-fill-conflict")
        assertNotNull(rule)
        assertTrue(rule.appliesTo("Anything"))
        assertTrue(rule.remediation.isNotEmpty())
    }
}
