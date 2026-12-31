package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeepValidationRulesTest {
    @Test
    fun ruleColumnPaddingRangeMetadataAndRunsClean() {
        val rule = DeepColumnPaddingRangeRule
        assertEquals("deep.column.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnGapRangeMetadataAndRunsClean() {
        val rule = DeepColumnGapRangeRule
        assertEquals("deep.column.gap-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnMarginRangeMetadataAndRunsClean() {
        val rule = DeepColumnMarginRangeRule
        assertEquals("deep.column.margin-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnAlignmentEnumMetadataAndRunsClean() {
        val rule = DeepColumnAlignmentEnumRule
        assertEquals("deep.column.alignment-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnArrangementEnumMetadataAndRunsClean() {
        val rule = DeepColumnArrangementEnumRule
        assertEquals("deep.column.arrangement-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnPaddingTypeMetadataAndRunsClean() {
        val rule = DeepColumnPaddingTypeRule
        assertEquals("deep.column.padding-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnGapTypeMetadataAndRunsClean() {
        val rule = DeepColumnGapTypeRule
        assertEquals("deep.column.gap-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnMinChildrenMetadataAndRunsClean() {
        val rule = DeepColumnMinChildrenRule
        assertEquals("deep.column.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnMaxChildrenMetadataAndRunsClean() {
        val rule = DeepColumnMaxChildrenRule
        assertEquals("deep.column.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingColumnIdMetadataAndRunsClean() {
        val rule = DeepColumnIdNamingRule
        assertEquals("deep.naming.column-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleColumnDepthBudgetMetadataAndRunsClean() {
        val rule = DeepColumnDepthRule
        assertEquals("deep.column.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowPaddingRangeMetadataAndRunsClean() {
        val rule = DeepRowPaddingRangeRule
        assertEquals("deep.row.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowGapRangeMetadataAndRunsClean() {
        val rule = DeepRowGapRangeRule
        assertEquals("deep.row.gap-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowMarginRangeMetadataAndRunsClean() {
        val rule = DeepRowMarginRangeRule
        assertEquals("deep.row.margin-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowAlignmentEnumMetadataAndRunsClean() {
        val rule = DeepRowAlignmentEnumRule
        assertEquals("deep.row.alignment-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowArrangementEnumMetadataAndRunsClean() {
        val rule = DeepRowArrangementEnumRule
        assertEquals("deep.row.arrangement-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowPaddingTypeMetadataAndRunsClean() {
        val rule = DeepRowPaddingTypeRule
        assertEquals("deep.row.padding-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowGapTypeMetadataAndRunsClean() {
        val rule = DeepRowGapTypeRule
        assertEquals("deep.row.gap-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowMinChildrenMetadataAndRunsClean() {
        val rule = DeepRowMinChildrenRule
        assertEquals("deep.row.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowMaxChildrenMetadataAndRunsClean() {
        val rule = DeepRowMaxChildrenRule
        assertEquals("deep.row.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingRowIdMetadataAndRunsClean() {
        val rule = DeepRowIdNamingRule
        assertEquals("deep.naming.row-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRowDepthBudgetMetadataAndRunsClean() {
        val rule = DeepRowDepthRule
        assertEquals("deep.row.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBoxPaddingRangeMetadataAndRunsClean() {
        val rule = DeepBoxPaddingRangeRule
        assertEquals("deep.box.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBoxCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepBoxCornerRadiusRangeRule
        assertEquals("deep.box.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBoxElevationRangeMetadataAndRunsClean() {
        val rule = DeepBoxElevationRangeRule
        assertEquals("deep.box.elevation-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBoxAlignmentEnumMetadataAndRunsClean() {
        val rule = DeepBoxAlignmentEnumRule
        assertEquals("deep.box.alignment-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBoxMaxChildrenMetadataAndRunsClean() {
        val rule = DeepBoxMaxChildrenRule
        assertEquals("deep.box.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingBoxIdMetadataAndRunsClean() {
        val rule = DeepBoxIdNamingRule
        assertEquals("deep.naming.box-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBoxDepthBudgetMetadataAndRunsClean() {
        val rule = DeepBoxDepthRule
        assertEquals("deep.box.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextRequiresTextMetadataAndRunsClean() {
        val rule = DeepTextRequiresTextRule
        assertEquals("deep.text.requires-text", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextNonblankTextMetadataAndRunsClean() {
        val rule = DeepTextNonBlankTextRule
        assertEquals("deep.text.nonblank-text", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextPlaceholderTextMetadataAndRunsClean() {
        val rule = DeepTextPlaceholderTextRule
        assertEquals("deep.text.placeholder-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextLongTextMetadataAndRunsClean() {
        val rule = DeepTextLongTextRule
        assertEquals("deep.text.long-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFontSizeRangeMetadataAndRunsClean() {
        val rule = DeepTextFontSizeRangeRule
        assertEquals("deep.text.font-size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextLineHeightRangeMetadataAndRunsClean() {
        val rule = DeepTextLineHeightRangeRule
        assertEquals("deep.text.line-height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextLetterSpacingRangeMetadataAndRunsClean() {
        val rule = DeepTextLetterSpacingRangeRule
        assertEquals("deep.text.letter-spacing-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextMaxLinesRangeMetadataAndRunsClean() {
        val rule = DeepTextMaxLinesRangeRule
        assertEquals("deep.text.max-lines-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFontWeightEnumMetadataAndRunsClean() {
        val rule = DeepTextFontWeightEnumRule
        assertEquals("deep.text.font-weight-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextTextAlignEnumMetadataAndRunsClean() {
        val rule = DeepTextTextAlignEnumRule
        assertEquals("deep.text.text-align-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextOverflowEnumMetadataAndRunsClean() {
        val rule = DeepTextOverflowEnumRule
        assertEquals("deep.text.overflow-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextTextTypeMetadataAndRunsClean() {
        val rule = DeepTextTextTypeRule
        assertEquals("deep.text.text-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFontSizeTypeMetadataAndRunsClean() {
        val rule = DeepTextFontSizeTypeRule
        assertEquals("deep.text.font-size-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextColorTypeMetadataAndRunsClean() {
        val rule = DeepTextColorTypeRule
        assertEquals("deep.text.color-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextMaxChildrenMetadataAndRunsClean() {
        val rule = DeepTextMaxChildrenRule
        assertEquals("deep.text.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingTextIdMetadataAndRunsClean() {
        val rule = DeepTextIdNamingRule
        assertEquals("deep.naming.text-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextDepthBudgetMetadataAndRunsClean() {
        val rule = DeepTextDepthRule
        assertEquals("deep.text.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonRequiresLabelMetadataAndRunsClean() {
        val rule = DeepButtonRequiresLabelRule
        assertEquals("deep.button.requires-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonNonblankLabelMetadataAndRunsClean() {
        val rule = DeepButtonNonBlankLabelRule
        assertEquals("deep.button.nonblank-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonPlaceholderLabelMetadataAndRunsClean() {
        val rule = DeepButtonPlaceholderLabelRule
        assertEquals("deep.button.placeholder-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonLongLabelMetadataAndRunsClean() {
        val rule = DeepButtonLongLabelRule
        assertEquals("deep.button.long-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonHeightRangeMetadataAndRunsClean() {
        val rule = DeepButtonHeightRangeRule
        assertEquals("deep.button.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepButtonCornerRadiusRangeRule
        assertEquals("deep.button.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonElevationRangeMetadataAndRunsClean() {
        val rule = DeepButtonElevationRangeRule
        assertEquals("deep.button.elevation-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonFontSizeRangeMetadataAndRunsClean() {
        val rule = DeepButtonFontSizeRangeRule
        assertEquals("deep.button.font-size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonVariantEnumMetadataAndRunsClean() {
        val rule = DeepButtonVariantEnumRule
        assertEquals("deep.button.variant-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonLabelTypeMetadataAndRunsClean() {
        val rule = DeepButtonLabelTypeRule
        assertEquals("deep.button.label-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonEnabledTypeMetadataAndRunsClean() {
        val rule = DeepButtonEnabledTypeRule
        assertEquals("deep.button.enabled-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonMaxChildrenMetadataAndRunsClean() {
        val rule = DeepButtonMaxChildrenRule
        assertEquals("deep.button.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yButtonTouchTargetMetadataAndRunsClean() {
        val rule = DeepButtonTouchTargetRule
        assertEquals("deep.a11y.button-touch-target", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingButtonIdMetadataAndRunsClean() {
        val rule = DeepButtonIdNamingRule
        assertEquals("deep.naming.button-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonDepthBudgetMetadataAndRunsClean() {
        val rule = DeepButtonDepthRule
        assertEquals("deep.button.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageRequiresSrcMetadataAndRunsClean() {
        val rule = DeepImageRequiresSrcRule
        assertEquals("deep.image.requires-src", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageNonblankSrcMetadataAndRunsClean() {
        val rule = DeepImageNonBlankSrcRule
        assertEquals("deep.image.nonblank-src", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImagePlaceholderSrcMetadataAndRunsClean() {
        val rule = DeepImagePlaceholderSrcRule
        assertEquals("deep.image.placeholder-src", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageLongSrcMetadataAndRunsClean() {
        val rule = DeepImageLongSrcRule
        assertEquals("deep.image.long-src", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageWidthRangeMetadataAndRunsClean() {
        val rule = DeepImageWidthRangeRule
        assertEquals("deep.image.width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageHeightRangeMetadataAndRunsClean() {
        val rule = DeepImageHeightRangeRule
        assertEquals("deep.image.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepImageCornerRadiusRangeRule
        assertEquals("deep.image.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageContentScaleEnumMetadataAndRunsClean() {
        val rule = DeepImageContentScaleEnumRule
        assertEquals("deep.image.content-scale-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageSrcTypeMetadataAndRunsClean() {
        val rule = DeepImageSrcTypeRule
        assertEquals("deep.image.src-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageMaxChildrenMetadataAndRunsClean() {
        val rule = DeepImageMaxChildrenRule
        assertEquals("deep.image.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yImageLabelMetadataAndRunsClean() {
        val rule = DeepImageAccessibilityLabelRule
        assertEquals("deep.a11y.image-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingImageIdMetadataAndRunsClean() {
        val rule = DeepImageIdNamingRule
        assertEquals("deep.naming.image-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageDepthBudgetMetadataAndRunsClean() {
        val rule = DeepImageDepthRule
        assertEquals("deep.image.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconRequiresIconMetadataAndRunsClean() {
        val rule = DeepIconRequiresIconRule
        assertEquals("deep.icon.requires-icon", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconNonblankIconMetadataAndRunsClean() {
        val rule = DeepIconNonBlankIconRule
        assertEquals("deep.icon.nonblank-icon", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconPlaceholderIconMetadataAndRunsClean() {
        val rule = DeepIconPlaceholderIconRule
        assertEquals("deep.icon.placeholder-icon", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconLongIconMetadataAndRunsClean() {
        val rule = DeepIconLongIconRule
        assertEquals("deep.icon.long-icon", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconSizeRangeMetadataAndRunsClean() {
        val rule = DeepIconSizeRangeRule
        assertEquals("deep.icon.size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconIconTypeMetadataAndRunsClean() {
        val rule = DeepIconIconTypeRule
        assertEquals("deep.icon.icon-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconColorTypeMetadataAndRunsClean() {
        val rule = DeepIconColorTypeRule
        assertEquals("deep.icon.color-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconMaxChildrenMetadataAndRunsClean() {
        val rule = DeepIconMaxChildrenRule
        assertEquals("deep.icon.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yIconLabelMetadataAndRunsClean() {
        val rule = DeepIconAccessibilityLabelRule
        assertEquals("deep.a11y.icon-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingIconIdMetadataAndRunsClean() {
        val rule = DeepIconIdNamingRule
        assertEquals("deep.naming.icon-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconDepthBudgetMetadataAndRunsClean() {
        val rule = DeepIconDepthRule
        assertEquals("deep.icon.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldRequiresLabelMetadataAndRunsClean() {
        val rule = DeepTextFieldRequiresLabelRule
        assertEquals("deep.text-field.requires-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldNonblankLabelMetadataAndRunsClean() {
        val rule = DeepTextFieldNonBlankLabelRule
        assertEquals("deep.text-field.nonblank-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldPlaceholderLabelMetadataAndRunsClean() {
        val rule = DeepTextFieldPlaceholderLabelRule
        assertEquals("deep.text-field.placeholder-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldLongLabelMetadataAndRunsClean() {
        val rule = DeepTextFieldLongLabelRule
        assertEquals("deep.text-field.long-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldMaxLengthRangeMetadataAndRunsClean() {
        val rule = DeepTextFieldMaxLengthRangeRule
        assertEquals("deep.text-field.max-length-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldFontSizeRangeMetadataAndRunsClean() {
        val rule = DeepTextFieldFontSizeRangeRule
        assertEquals("deep.text-field.font-size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepTextFieldCornerRadiusRangeRule
        assertEquals("deep.text-field.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldKeyboardTypeEnumMetadataAndRunsClean() {
        val rule = DeepTextFieldKeyboardTypeEnumRule
        assertEquals("deep.text-field.keyboard-type-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldImeActionEnumMetadataAndRunsClean() {
        val rule = DeepTextFieldImeActionEnumRule
        assertEquals("deep.text-field.ime-action-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldLabelTypeMetadataAndRunsClean() {
        val rule = DeepTextFieldLabelTypeRule
        assertEquals("deep.text-field.label-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldPlaceholderTypeMetadataAndRunsClean() {
        val rule = DeepTextFieldPlaceholderTypeRule
        assertEquals("deep.text-field.placeholder-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldEnabledTypeMetadataAndRunsClean() {
        val rule = DeepTextFieldEnabledTypeRule
        assertEquals("deep.text-field.enabled-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldMaxChildrenMetadataAndRunsClean() {
        val rule = DeepTextFieldMaxChildrenRule
        assertEquals("deep.text-field.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingTextFieldIdMetadataAndRunsClean() {
        val rule = DeepTextFieldIdNamingRule
        assertEquals("deep.naming.text-field-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldDepthBudgetMetadataAndRunsClean() {
        val rule = DeepTextFieldDepthRule
        assertEquals("deep.text-field.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchRequiresCheckedMetadataAndRunsClean() {
        val rule = DeepSwitchRequiresCheckedRule
        assertEquals("deep.switch.requires-checked", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchWidthRangeMetadataAndRunsClean() {
        val rule = DeepSwitchWidthRangeRule
        assertEquals("deep.switch.width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchHeightRangeMetadataAndRunsClean() {
        val rule = DeepSwitchHeightRangeRule
        assertEquals("deep.switch.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchCheckedTypeMetadataAndRunsClean() {
        val rule = DeepSwitchCheckedTypeRule
        assertEquals("deep.switch.checked-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchEnabledTypeMetadataAndRunsClean() {
        val rule = DeepSwitchEnabledTypeRule
        assertEquals("deep.switch.enabled-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchMaxChildrenMetadataAndRunsClean() {
        val rule = DeepSwitchMaxChildrenRule
        assertEquals("deep.switch.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11ySwitchLabelMetadataAndRunsClean() {
        val rule = DeepSwitchAccessibilityLabelRule
        assertEquals("deep.a11y.switch-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11ySwitchTouchTargetMetadataAndRunsClean() {
        val rule = DeepSwitchTouchTargetRule
        assertEquals("deep.a11y.switch-touch-target", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingSwitchIdMetadataAndRunsClean() {
        val rule = DeepSwitchIdNamingRule
        assertEquals("deep.naming.switch-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchDepthBudgetMetadataAndRunsClean() {
        val rule = DeepSwitchDepthRule
        assertEquals("deep.switch.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCheckboxRequiresCheckedMetadataAndRunsClean() {
        val rule = DeepCheckboxRequiresCheckedRule
        assertEquals("deep.checkbox.requires-checked", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCheckboxSizeRangeMetadataAndRunsClean() {
        val rule = DeepCheckboxSizeRangeRule
        assertEquals("deep.checkbox.size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCheckboxCheckedTypeMetadataAndRunsClean() {
        val rule = DeepCheckboxCheckedTypeRule
        assertEquals("deep.checkbox.checked-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCheckboxMaxChildrenMetadataAndRunsClean() {
        val rule = DeepCheckboxMaxChildrenRule
        assertEquals("deep.checkbox.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yCheckboxLabelMetadataAndRunsClean() {
        val rule = DeepCheckboxAccessibilityLabelRule
        assertEquals("deep.a11y.checkbox-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yCheckboxTouchTargetMetadataAndRunsClean() {
        val rule = DeepCheckboxTouchTargetRule
        assertEquals("deep.a11y.checkbox-touch-target", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingCheckboxIdMetadataAndRunsClean() {
        val rule = DeepCheckboxIdNamingRule
        assertEquals("deep.naming.checkbox-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCheckboxDepthBudgetMetadataAndRunsClean() {
        val rule = DeepCheckboxDepthRule
        assertEquals("deep.checkbox.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderRequiresValueMetadataAndRunsClean() {
        val rule = DeepSliderRequiresValueRule
        assertEquals("deep.slider.requires-value", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderRequiresMinMetadataAndRunsClean() {
        val rule = DeepSliderRequiresMinRule
        assertEquals("deep.slider.requires-min", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderRequiresMaxMetadataAndRunsClean() {
        val rule = DeepSliderRequiresMaxRule
        assertEquals("deep.slider.requires-max", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderValueRangeMetadataAndRunsClean() {
        val rule = DeepSliderValueRangeRule
        assertEquals("deep.slider.value-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderStepsRangeMetadataAndRunsClean() {
        val rule = DeepSliderStepsRangeRule
        assertEquals("deep.slider.steps-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderValueTypeMetadataAndRunsClean() {
        val rule = DeepSliderValueTypeRule
        assertEquals("deep.slider.value-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderMinTypeMetadataAndRunsClean() {
        val rule = DeepSliderMinTypeRule
        assertEquals("deep.slider.min-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderMaxTypeMetadataAndRunsClean() {
        val rule = DeepSliderMaxTypeRule
        assertEquals("deep.slider.max-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderMaxChildrenMetadataAndRunsClean() {
        val rule = DeepSliderMaxChildrenRule
        assertEquals("deep.slider.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11ySliderLabelMetadataAndRunsClean() {
        val rule = DeepSliderAccessibilityLabelRule
        assertEquals("deep.a11y.slider-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderMinLtMaxMetadataAndRunsClean() {
        val rule = DeepSliderMinLtMaxRule
        assertEquals("deep.slider.min-lt-max", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderValueGteMinMetadataAndRunsClean() {
        val rule = DeepSliderValueGteMinRule
        assertEquals("deep.slider.value-gte-min", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderValueLteMaxMetadataAndRunsClean() {
        val rule = DeepSliderValueLteMaxRule
        assertEquals("deep.slider.value-lte-max", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingSliderIdMetadataAndRunsClean() {
        val rule = DeepSliderIdNamingRule
        assertEquals("deep.naming.slider-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderDepthBudgetMetadataAndRunsClean() {
        val rule = DeepSliderDepthRule
        assertEquals("deep.slider.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCardPaddingRangeMetadataAndRunsClean() {
        val rule = DeepCardPaddingRangeRule
        assertEquals("deep.card.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCardCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepCardCornerRadiusRangeRule
        assertEquals("deep.card.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCardElevationRangeMetadataAndRunsClean() {
        val rule = DeepCardElevationRangeRule
        assertEquals("deep.card.elevation-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCardMinChildrenMetadataAndRunsClean() {
        val rule = DeepCardMinChildrenRule
        assertEquals("deep.card.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCardMaxChildrenMetadataAndRunsClean() {
        val rule = DeepCardMaxChildrenRule
        assertEquals("deep.card.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingCardIdMetadataAndRunsClean() {
        val rule = DeepCardIdNamingRule
        assertEquals("deep.naming.card-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCardDepthBudgetMetadataAndRunsClean() {
        val rule = DeepCardDepthRule
        assertEquals("deep.card.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListGapRangeMetadataAndRunsClean() {
        val rule = DeepListGapRangeRule
        assertEquals("deep.list.gap-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListPaddingRangeMetadataAndRunsClean() {
        val rule = DeepListPaddingRangeRule
        assertEquals("deep.list.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListOrientationEnumMetadataAndRunsClean() {
        val rule = DeepListOrientationEnumRule
        assertEquals("deep.list.orientation-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListMinChildrenMetadataAndRunsClean() {
        val rule = DeepListMinChildrenRule
        assertEquals("deep.list.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListMaxChildrenMetadataAndRunsClean() {
        val rule = DeepListMaxChildrenRule
        assertEquals("deep.list.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListChildKindsMetadataAndRunsClean() {
        val rule = DeepListChildKindsRule
        assertEquals("deep.list.child-kinds", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingListIdMetadataAndRunsClean() {
        val rule = DeepListIdNamingRule
        assertEquals("deep.naming.list-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListDepthBudgetMetadataAndRunsClean() {
        val rule = DeepListDepthRule
        assertEquals("deep.list.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListItemHeightRangeMetadataAndRunsClean() {
        val rule = DeepListItemHeightRangeRule
        assertEquals("deep.list-item.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListItemPaddingRangeMetadataAndRunsClean() {
        val rule = DeepListItemPaddingRangeRule
        assertEquals("deep.list-item.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListItemMaxChildrenMetadataAndRunsClean() {
        val rule = DeepListItemMaxChildrenRule
        assertEquals("deep.list-item.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListItemInsideListMetadataAndRunsClean() {
        val rule = DeepListItemInsideListRule
        assertEquals("deep.list-item.inside-list", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yListItemTouchTargetMetadataAndRunsClean() {
        val rule = DeepListItemTouchTargetRule
        assertEquals("deep.a11y.list-item-touch-target", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingListItemIdMetadataAndRunsClean() {
        val rule = DeepListItemIdNamingRule
        assertEquals("deep.naming.list-item-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListItemDepthBudgetMetadataAndRunsClean() {
        val rule = DeepListItemDepthRule
        assertEquals("deep.list-item.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarNonblankTitleMetadataAndRunsClean() {
        val rule = DeepTopBarNonBlankTitleRule
        assertEquals("deep.top-bar.nonblank-title", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarPlaceholderTitleMetadataAndRunsClean() {
        val rule = DeepTopBarPlaceholderTitleRule
        assertEquals("deep.top-bar.placeholder-title", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarLongTitleMetadataAndRunsClean() {
        val rule = DeepTopBarLongTitleRule
        assertEquals("deep.top-bar.long-title", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarHeightRangeMetadataAndRunsClean() {
        val rule = DeepTopBarHeightRangeRule
        assertEquals("deep.top-bar.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarElevationRangeMetadataAndRunsClean() {
        val rule = DeepTopBarElevationRangeRule
        assertEquals("deep.top-bar.elevation-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarMaxChildrenMetadataAndRunsClean() {
        val rule = DeepTopBarMaxChildrenRule
        assertEquals("deep.top-bar.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarInsideScaffoldMetadataAndRunsClean() {
        val rule = DeepTopBarInsideScaffoldRule
        assertEquals("deep.top-bar.inside-scaffold", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingTopBarIdMetadataAndRunsClean() {
        val rule = DeepTopBarIdNamingRule
        assertEquals("deep.naming.top-bar-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarDepthBudgetMetadataAndRunsClean() {
        val rule = DeepTopBarDepthRule
        assertEquals("deep.top-bar.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarHeightRangeMetadataAndRunsClean() {
        val rule = DeepBottomBarHeightRangeRule
        assertEquals("deep.bottom-bar.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarElevationRangeMetadataAndRunsClean() {
        val rule = DeepBottomBarElevationRangeRule
        assertEquals("deep.bottom-bar.elevation-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarMinChildrenMetadataAndRunsClean() {
        val rule = DeepBottomBarMinChildrenRule
        assertEquals("deep.bottom-bar.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarMaxChildrenMetadataAndRunsClean() {
        val rule = DeepBottomBarMaxChildrenRule
        assertEquals("deep.bottom-bar.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarInsideScaffoldMetadataAndRunsClean() {
        val rule = DeepBottomBarInsideScaffoldRule
        assertEquals("deep.bottom-bar.inside-scaffold", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingBottomBarIdMetadataAndRunsClean() {
        val rule = DeepBottomBarIdNamingRule
        assertEquals("deep.naming.bottom-bar-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarDepthBudgetMetadataAndRunsClean() {
        val rule = DeepBottomBarDepthRule
        assertEquals("deep.bottom-bar.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTabsHeightRangeMetadataAndRunsClean() {
        val rule = DeepTabsHeightRangeRule
        assertEquals("deep.tabs.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTabsScrollableEnumMetadataAndRunsClean() {
        val rule = DeepTabsScrollableEnumRule
        assertEquals("deep.tabs.scrollable-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTabsMinChildrenMetadataAndRunsClean() {
        val rule = DeepTabsMinChildrenRule
        assertEquals("deep.tabs.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTabsMaxChildrenMetadataAndRunsClean() {
        val rule = DeepTabsMaxChildrenRule
        assertEquals("deep.tabs.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingTabsIdMetadataAndRunsClean() {
        val rule = DeepTabsIdNamingRule
        assertEquals("deep.naming.tabs-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTabsDepthBudgetMetadataAndRunsClean() {
        val rule = DeepTabsDepthRule
        assertEquals("deep.tabs.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipRequiresLabelMetadataAndRunsClean() {
        val rule = DeepChipRequiresLabelRule
        assertEquals("deep.chip.requires-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipNonblankLabelMetadataAndRunsClean() {
        val rule = DeepChipNonBlankLabelRule
        assertEquals("deep.chip.nonblank-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipPlaceholderLabelMetadataAndRunsClean() {
        val rule = DeepChipPlaceholderLabelRule
        assertEquals("deep.chip.placeholder-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipLongLabelMetadataAndRunsClean() {
        val rule = DeepChipLongLabelRule
        assertEquals("deep.chip.long-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipHeightRangeMetadataAndRunsClean() {
        val rule = DeepChipHeightRangeRule
        assertEquals("deep.chip.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepChipCornerRadiusRangeRule
        assertEquals("deep.chip.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipVariantEnumMetadataAndRunsClean() {
        val rule = DeepChipVariantEnumRule
        assertEquals("deep.chip.variant-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipSelectedTypeMetadataAndRunsClean() {
        val rule = DeepChipSelectedTypeRule
        assertEquals("deep.chip.selected-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipMaxChildrenMetadataAndRunsClean() {
        val rule = DeepChipMaxChildrenRule
        assertEquals("deep.chip.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yChipTouchTargetMetadataAndRunsClean() {
        val rule = DeepChipTouchTargetRule
        assertEquals("deep.a11y.chip-touch-target", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingChipIdMetadataAndRunsClean() {
        val rule = DeepChipIdNamingRule
        assertEquals("deep.naming.chip-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipDepthBudgetMetadataAndRunsClean() {
        val rule = DeepChipDepthRule
        assertEquals("deep.chip.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabRequiresIconMetadataAndRunsClean() {
        val rule = DeepFabRequiresIconRule
        assertEquals("deep.fab.requires-icon", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabNonblankIconMetadataAndRunsClean() {
        val rule = DeepFabNonBlankIconRule
        assertEquals("deep.fab.nonblank-icon", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabPlaceholderIconMetadataAndRunsClean() {
        val rule = DeepFabPlaceholderIconRule
        assertEquals("deep.fab.placeholder-icon", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabLongIconMetadataAndRunsClean() {
        val rule = DeepFabLongIconRule
        assertEquals("deep.fab.long-icon", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabSizeRangeMetadataAndRunsClean() {
        val rule = DeepFabSizeRangeRule
        assertEquals("deep.fab.size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabElevationRangeMetadataAndRunsClean() {
        val rule = DeepFabElevationRangeRule
        assertEquals("deep.fab.elevation-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabSizeVariantEnumMetadataAndRunsClean() {
        val rule = DeepFabSizeVariantEnumRule
        assertEquals("deep.fab.size-variant-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabMaxChildrenMetadataAndRunsClean() {
        val rule = DeepFabMaxChildrenRule
        assertEquals("deep.fab.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabInsideScaffoldMetadataAndRunsClean() {
        val rule = DeepFabInsideScaffoldRule
        assertEquals("deep.fab.inside-scaffold", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yFabLabelMetadataAndRunsClean() {
        val rule = DeepFabAccessibilityLabelRule
        assertEquals("deep.a11y.fab-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yFabTouchTargetMetadataAndRunsClean() {
        val rule = DeepFabTouchTargetRule
        assertEquals("deep.a11y.fab-touch-target", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingFabIdMetadataAndRunsClean() {
        val rule = DeepFabIdNamingRule
        assertEquals("deep.naming.fab-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleFabDepthBudgetMetadataAndRunsClean() {
        val rule = DeepFabDepthRule
        assertEquals("deep.fab.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogRequiresTitleMetadataAndRunsClean() {
        val rule = DeepDialogRequiresTitleRule
        assertEquals("deep.dialog.requires-title", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogNonblankTitleMetadataAndRunsClean() {
        val rule = DeepDialogNonBlankTitleRule
        assertEquals("deep.dialog.nonblank-title", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogPlaceholderTitleMetadataAndRunsClean() {
        val rule = DeepDialogPlaceholderTitleRule
        assertEquals("deep.dialog.placeholder-title", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogLongTitleMetadataAndRunsClean() {
        val rule = DeepDialogLongTitleRule
        assertEquals("deep.dialog.long-title", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepDialogCornerRadiusRangeRule
        assertEquals("deep.dialog.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogPaddingRangeMetadataAndRunsClean() {
        val rule = DeepDialogPaddingRangeRule
        assertEquals("deep.dialog.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogMaxWidthRangeMetadataAndRunsClean() {
        val rule = DeepDialogMaxWidthRangeRule
        assertEquals("deep.dialog.max-width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogMinChildrenMetadataAndRunsClean() {
        val rule = DeepDialogMinChildrenRule
        assertEquals("deep.dialog.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogMaxChildrenMetadataAndRunsClean() {
        val rule = DeepDialogMaxChildrenRule
        assertEquals("deep.dialog.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogNoNestedDialogMetadataAndRunsClean() {
        val rule = DeepDialogNoNestedDialogRule
        assertEquals("deep.dialog.no-nested-dialog", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingDialogIdMetadataAndRunsClean() {
        val rule = DeepDialogIdNamingRule
        assertEquals("deep.naming.dialog-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogDepthBudgetMetadataAndRunsClean() {
        val rule = DeepDialogDepthRule
        assertEquals("deep.dialog.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerWidthRangeMetadataAndRunsClean() {
        val rule = DeepSpacerWidthRangeRule
        assertEquals("deep.spacer.width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerHeightRangeMetadataAndRunsClean() {
        val rule = DeepSpacerHeightRangeRule
        assertEquals("deep.spacer.height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerMaxChildrenMetadataAndRunsClean() {
        val rule = DeepSpacerMaxChildrenRule
        assertEquals("deep.spacer.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingSpacerIdMetadataAndRunsClean() {
        val rule = DeepSpacerIdNamingRule
        assertEquals("deep.naming.spacer-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerDepthBudgetMetadataAndRunsClean() {
        val rule = DeepSpacerDepthRule
        assertEquals("deep.spacer.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerThicknessRangeMetadataAndRunsClean() {
        val rule = DeepDividerThicknessRangeRule
        assertEquals("deep.divider.thickness-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerIndentRangeMetadataAndRunsClean() {
        val rule = DeepDividerIndentRangeRule
        assertEquals("deep.divider.indent-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerOrientationEnumMetadataAndRunsClean() {
        val rule = DeepDividerOrientationEnumRule
        assertEquals("deep.divider.orientation-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerMaxChildrenMetadataAndRunsClean() {
        val rule = DeepDividerMaxChildrenRule
        assertEquals("deep.divider.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingDividerIdMetadataAndRunsClean() {
        val rule = DeepDividerIdNamingRule
        assertEquals("deep.naming.divider-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerDepthBudgetMetadataAndRunsClean() {
        val rule = DeepDividerDepthRule
        assertEquals("deep.divider.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressValueRangeMetadataAndRunsClean() {
        val rule = DeepProgressValueRangeRule
        assertEquals("deep.progress.value-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressStrokeWidthRangeMetadataAndRunsClean() {
        val rule = DeepProgressStrokeWidthRangeRule
        assertEquals("deep.progress.stroke-width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressSizeRangeMetadataAndRunsClean() {
        val rule = DeepProgressSizeRangeRule
        assertEquals("deep.progress.size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressVariantEnumMetadataAndRunsClean() {
        val rule = DeepProgressVariantEnumRule
        assertEquals("deep.progress.variant-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressMaxChildrenMetadataAndRunsClean() {
        val rule = DeepProgressMaxChildrenRule
        assertEquals("deep.progress.max-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yProgressLabelMetadataAndRunsClean() {
        val rule = DeepProgressAccessibilityLabelRule
        assertEquals("deep.a11y.progress-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressValueUnitValueMetadataAndRunsClean() {
        val rule = DeepProgressValueUnitValueRule
        assertEquals("deep.progress.value-unit-value", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingProgressIdMetadataAndRunsClean() {
        val rule = DeepProgressIdNamingRule
        assertEquals("deep.naming.progress-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressDepthBudgetMetadataAndRunsClean() {
        val rule = DeepProgressDepthRule
        assertEquals("deep.progress.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleAvatarSizeRangeMetadataAndRunsClean() {
        val rule = DeepAvatarSizeRangeRule
        assertEquals("deep.avatar.size-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleAvatarCornerRadiusRangeMetadataAndRunsClean() {
        val rule = DeepAvatarCornerRadiusRangeRule
        assertEquals("deep.avatar.corner-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleAvatarMaxChildrenMetadataAndRunsClean() {
        val rule = DeepAvatarMaxChildrenRule
        assertEquals("deep.avatar.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yAvatarLabelMetadataAndRunsClean() {
        val rule = DeepAvatarAccessibilityLabelRule
        assertEquals("deep.a11y.avatar-label", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingAvatarIdMetadataAndRunsClean() {
        val rule = DeepAvatarIdNamingRule
        assertEquals("deep.naming.avatar-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleAvatarDepthBudgetMetadataAndRunsClean() {
        val rule = DeepAvatarDepthRule
        assertEquals("deep.avatar.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBadgeMaxCountRangeMetadataAndRunsClean() {
        val rule = DeepBadgeMaxCountRangeRule
        assertEquals("deep.badge.max-count-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBadgeMaxChildrenMetadataAndRunsClean() {
        val rule = DeepBadgeMaxChildrenRule
        assertEquals("deep.badge.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingBadgeIdMetadataAndRunsClean() {
        val rule = DeepBadgeIdNamingRule
        assertEquals("deep.naming.badge-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBadgeDepthBudgetMetadataAndRunsClean() {
        val rule = DeepBadgeDepthRule
        assertEquals("deep.badge.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScaffoldMinChildrenMetadataAndRunsClean() {
        val rule = DeepScaffoldMinChildrenRule
        assertEquals("deep.scaffold.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScaffoldMaxChildrenMetadataAndRunsClean() {
        val rule = DeepScaffoldMaxChildrenRule
        assertEquals("deep.scaffold.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScaffoldNoNestedScaffoldMetadataAndRunsClean() {
        val rule = DeepScaffoldNoNestedScaffoldRule
        assertEquals("deep.scaffold.no-nested-scaffold", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingScaffoldIdMetadataAndRunsClean() {
        val rule = DeepScaffoldIdNamingRule
        assertEquals("deep.naming.scaffold-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScaffoldDepthBudgetMetadataAndRunsClean() {
        val rule = DeepScaffoldDepthRule
        assertEquals("deep.scaffold.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScrollPaddingRangeMetadataAndRunsClean() {
        val rule = DeepScrollPaddingRangeRule
        assertEquals("deep.scroll.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScrollOrientationEnumMetadataAndRunsClean() {
        val rule = DeepScrollOrientationEnumRule
        assertEquals("deep.scroll.orientation-enum", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScrollMinChildrenMetadataAndRunsClean() {
        val rule = DeepScrollMinChildrenRule
        assertEquals("deep.scroll.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScrollMaxChildrenMetadataAndRunsClean() {
        val rule = DeepScrollMaxChildrenRule
        assertEquals("deep.scroll.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingScrollIdMetadataAndRunsClean() {
        val rule = DeepScrollIdNamingRule
        assertEquals("deep.naming.scroll-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScrollDepthBudgetMetadataAndRunsClean() {
        val rule = DeepScrollDepthRule
        assertEquals("deep.scroll.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridRequiresColumnsMetadataAndRunsClean() {
        val rule = DeepGridRequiresColumnsRule
        assertEquals("deep.grid.requires-columns", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridColumnsRangeMetadataAndRunsClean() {
        val rule = DeepGridColumnsRangeRule
        assertEquals("deep.grid.columns-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridGapRangeMetadataAndRunsClean() {
        val rule = DeepGridGapRangeRule
        assertEquals("deep.grid.gap-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridPaddingRangeMetadataAndRunsClean() {
        val rule = DeepGridPaddingRangeRule
        assertEquals("deep.grid.padding-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridColumnsTypeMetadataAndRunsClean() {
        val rule = DeepGridColumnsTypeRule
        assertEquals("deep.grid.columns-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridMinChildrenMetadataAndRunsClean() {
        val rule = DeepGridMinChildrenRule
        assertEquals("deep.grid.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridMaxChildrenMetadataAndRunsClean() {
        val rule = DeepGridMaxChildrenRule
        assertEquals("deep.grid.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingGridIdMetadataAndRunsClean() {
        val rule = DeepGridIdNamingRule
        assertEquals("deep.naming.grid-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridDepthBudgetMetadataAndRunsClean() {
        val rule = DeepGridDepthRule
        assertEquals("deep.grid.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentInstanceRequiresComponentMetadataAndRunsClean() {
        val rule = DeepComponentInstanceRequiresComponentRule
        assertEquals("deep.component-instance.requires-component", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentInstanceNonblankComponentMetadataAndRunsClean() {
        val rule = DeepComponentInstanceNonBlankComponentRule
        assertEquals("deep.component-instance.nonblank-component", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentInstancePlaceholderComponentMetadataAndRunsClean() {
        val rule = DeepComponentInstancePlaceholderComponentRule
        assertEquals("deep.component-instance.placeholder-component", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentInstanceLongComponentMetadataAndRunsClean() {
        val rule = DeepComponentInstanceLongComponentRule
        assertEquals("deep.component-instance.long-component", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CONTENT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentInstanceComponentTypeMetadataAndRunsClean() {
        val rule = DeepComponentInstanceComponentTypeRule
        assertEquals("deep.component-instance.component-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentInstanceMaxChildrenMetadataAndRunsClean() {
        val rule = DeepComponentInstanceMaxChildrenRule
        assertEquals("deep.component-instance.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingComponentInstanceIdMetadataAndRunsClean() {
        val rule = DeepComponentInstanceIdNamingRule
        assertEquals("deep.naming.component-instance-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentInstanceDepthBudgetMetadataAndRunsClean() {
        val rule = DeepComponentInstanceDepthRule
        assertEquals("deep.component-instance.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConditionalRequiresConditionMetadataAndRunsClean() {
        val rule = DeepConditionalRequiresConditionRule
        assertEquals("deep.conditional.requires-condition", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConditionalConditionTypeMetadataAndRunsClean() {
        val rule = DeepConditionalConditionTypeRule
        assertEquals("deep.conditional.condition-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConditionalMinChildrenMetadataAndRunsClean() {
        val rule = DeepConditionalMinChildrenRule
        assertEquals("deep.conditional.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConditionalMaxChildrenMetadataAndRunsClean() {
        val rule = DeepConditionalMaxChildrenRule
        assertEquals("deep.conditional.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingConditionalIdMetadataAndRunsClean() {
        val rule = DeepConditionalIdNamingRule
        assertEquals("deep.naming.conditional-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConditionalDepthBudgetMetadataAndRunsClean() {
        val rule = DeepConditionalDepthRule
        assertEquals("deep.conditional.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRepeatRequiresItemsMetadataAndRunsClean() {
        val rule = DeepRepeatRequiresItemsRule
        assertEquals("deep.repeat.requires-items", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRepeatItemsTypeMetadataAndRunsClean() {
        val rule = DeepRepeatItemsTypeRule
        assertEquals("deep.repeat.items-type", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRepeatMinChildrenMetadataAndRunsClean() {
        val rule = DeepRepeatMinChildrenRule
        assertEquals("deep.repeat.min-children", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRepeatMaxChildrenMetadataAndRunsClean() {
        val rule = DeepRepeatMaxChildrenRule
        assertEquals("deep.repeat.max-children", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleNamingRepeatIdMetadataAndRunsClean() {
        val rule = DeepRepeatIdNamingRule
        assertEquals("deep.naming.repeat-id", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleRepeatDepthBudgetMetadataAndRunsClean() {
        val rule = DeepRepeatDepthRule
        assertEquals("deep.repeat.depth-budget", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.LAYOUT, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonOpacityRangeMetadataAndRunsClean() {
        val rule = DeepCommonOpacityRangeRule
        assertEquals("deep.common.opacity-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonRotationRangeMetadataAndRunsClean() {
        val rule = DeepCommonRotationRangeRule
        assertEquals("deep.common.rotation-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonScaleRangeMetadataAndRunsClean() {
        val rule = DeepCommonScaleRangeRule
        assertEquals("deep.common.scale-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonZIndexRangeMetadataAndRunsClean() {
        val rule = DeepCommonZIndexRangeRule
        assertEquals("deep.common.z-index-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonAspectRatioRangeMetadataAndRunsClean() {
        val rule = DeepCommonAspectRatioRangeRule
        assertEquals("deep.common.aspect-ratio-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonBorderWidthRangeMetadataAndRunsClean() {
        val rule = DeepCommonBorderWidthRangeRule
        assertEquals("deep.common.border-width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonShadowRadiusRangeMetadataAndRunsClean() {
        val rule = DeepCommonShadowRadiusRangeRule
        assertEquals("deep.common.shadow-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonBlurRadiusRangeMetadataAndRunsClean() {
        val rule = DeepCommonBlurRadiusRangeRule
        assertEquals("deep.common.blur-radius-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonMinWidthRangeMetadataAndRunsClean() {
        val rule = DeepCommonMinWidthRangeRule
        assertEquals("deep.common.min-width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonMinHeightRangeMetadataAndRunsClean() {
        val rule = DeepCommonMinHeightRangeRule
        assertEquals("deep.common.min-height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonMaxWidthRangeMetadataAndRunsClean() {
        val rule = DeepCommonMaxWidthRangeRule
        assertEquals("deep.common.max-width-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonMaxHeightRangeMetadataAndRunsClean() {
        val rule = DeepCommonMaxHeightRangeRule
        assertEquals("deep.common.max-height-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonWeightRangeMetadataAndRunsClean() {
        val rule = DeepCommonWeightRangeRule
        assertEquals("deep.common.weight-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonFlexRangeMetadataAndRunsClean() {
        val rule = DeepCommonFlexRangeRule
        assertEquals("deep.common.flex-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonOrderRangeMetadataAndRunsClean() {
        val rule = DeepCommonOrderRangeRule
        assertEquals("deep.common.order-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonLineClampRangeMetadataAndRunsClean() {
        val rule = DeepCommonLineClampRangeRule
        assertEquals("deep.common.line-clamp-range", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonVisibilityEnumMetadataAndRunsClean() {
        val rule = DeepCommonVisibilityEnumRule
        assertEquals("deep.common.visibility-enum", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonPositionEnumMetadataAndRunsClean() {
        val rule = DeepCommonPositionEnumRule
        assertEquals("deep.common.position-enum", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonOverflowEnumMetadataAndRunsClean() {
        val rule = DeepCommonOverflowEnumRule
        assertEquals("deep.common.overflow-enum", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonPointerEventsEnumMetadataAndRunsClean() {
        val rule = DeepCommonPointerEventsEnumRule
        assertEquals("deep.common.pointer-events-enum", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonTextDirectionEnumMetadataAndRunsClean() {
        val rule = DeepCommonTextDirectionEnumRule
        assertEquals("deep.common.text-direction-enum", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCommonCursorEnumMetadataAndRunsClean() {
        val rule = DeepCommonCursorEnumRule
        assertEquals("deep.common.cursor-enum", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.PROP_TYPE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextForbidsOnClickMetadataAndRunsClean() {
        val rule = DeepTextForbidsOnClickRule
        assertEquals("deep.text.forbids-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextForbidsCheckedMetadataAndRunsClean() {
        val rule = DeepTextForbidsCheckedRule
        assertEquals("deep.text.forbids-checked", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextForbidsSrcMetadataAndRunsClean() {
        val rule = DeepTextForbidsSrcRule
        assertEquals("deep.text.forbids-src", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextForbidsIconMetadataAndRunsClean() {
        val rule = DeepTextForbidsIconRule
        assertEquals("deep.text.forbids-icon", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerForbidsTextMetadataAndRunsClean() {
        val rule = DeepSpacerForbidsTextRule
        assertEquals("deep.spacer.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerForbidsLabelMetadataAndRunsClean() {
        val rule = DeepSpacerForbidsLabelRule
        assertEquals("deep.spacer.forbids-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerForbidsOnClickMetadataAndRunsClean() {
        val rule = DeepSpacerForbidsOnClickRule
        assertEquals("deep.spacer.forbids-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSpacerForbidsBackgroundMetadataAndRunsClean() {
        val rule = DeepSpacerForbidsBackgroundRule
        assertEquals("deep.spacer.forbids-background", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerForbidsTextMetadataAndRunsClean() {
        val rule = DeepDividerForbidsTextRule
        assertEquals("deep.divider.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerForbidsLabelMetadataAndRunsClean() {
        val rule = DeepDividerForbidsLabelRule
        assertEquals("deep.divider.forbids-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDividerForbidsOnClickMetadataAndRunsClean() {
        val rule = DeepDividerForbidsOnClickRule
        assertEquals("deep.divider.forbids-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageForbidsTextMetadataAndRunsClean() {
        val rule = DeepImageForbidsTextRule
        assertEquals("deep.image.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageForbidsCheckedMetadataAndRunsClean() {
        val rule = DeepImageForbidsCheckedRule
        assertEquals("deep.image.forbids-checked", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageForbidsOnClickMetadataAndRunsClean() {
        val rule = DeepImageForbidsOnClickRule
        assertEquals("deep.image.forbids-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconForbidsTextMetadataAndRunsClean() {
        val rule = DeepIconForbidsTextRule
        assertEquals("deep.icon.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconForbidsPlaceholderMetadataAndRunsClean() {
        val rule = DeepIconForbidsPlaceholderRule
        assertEquals("deep.icon.forbids-placeholder", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchForbidsTextMetadataAndRunsClean() {
        val rule = DeepSwitchForbidsTextRule
        assertEquals("deep.switch.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSwitchForbidsSrcMetadataAndRunsClean() {
        val rule = DeepSwitchForbidsSrcRule
        assertEquals("deep.switch.forbids-src", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCheckboxForbidsTextMetadataAndRunsClean() {
        val rule = DeepCheckboxForbidsTextRule
        assertEquals("deep.checkbox.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCheckboxForbidsSrcMetadataAndRunsClean() {
        val rule = DeepCheckboxForbidsSrcRule
        assertEquals("deep.checkbox.forbids-src", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderForbidsTextMetadataAndRunsClean() {
        val rule = DeepSliderForbidsTextRule
        assertEquals("deep.slider.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderForbidsSrcMetadataAndRunsClean() {
        val rule = DeepSliderForbidsSrcRule
        assertEquals("deep.slider.forbids-src", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleSliderForbidsIconMetadataAndRunsClean() {
        val rule = DeepSliderForbidsIconRule
        assertEquals("deep.slider.forbids-icon", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressForbidsOnClickMetadataAndRunsClean() {
        val rule = DeepProgressForbidsOnClickRule
        assertEquals("deep.progress.forbids-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleProgressForbidsTextMetadataAndRunsClean() {
        val rule = DeepProgressForbidsTextRule
        assertEquals("deep.progress.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleAvatarForbidsTextMetadataAndRunsClean() {
        val rule = DeepAvatarForbidsTextRule
        assertEquals("deep.avatar.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleAvatarForbidsOnClickMetadataAndRunsClean() {
        val rule = DeepAvatarForbidsOnClickRule
        assertEquals("deep.avatar.forbids-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarForbidsCheckedMetadataAndRunsClean() {
        val rule = DeepTopBarForbidsCheckedRule
        assertEquals("deep.top-bar.forbids-checked", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarForbidsSrcMetadataAndRunsClean() {
        val rule = DeepTopBarForbidsSrcRule
        assertEquals("deep.top-bar.forbids-src", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarForbidsTextMetadataAndRunsClean() {
        val rule = DeepBottomBarForbidsTextRule
        assertEquals("deep.bottom-bar.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleBottomBarForbidsCheckedMetadataAndRunsClean() {
        val rule = DeepBottomBarForbidsCheckedRule
        assertEquals("deep.bottom-bar.forbids-checked", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridForbidsTextMetadataAndRunsClean() {
        val rule = DeepGridForbidsTextRule
        assertEquals("deep.grid.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleGridForbidsLabelMetadataAndRunsClean() {
        val rule = DeepGridForbidsLabelRule
        assertEquals("deep.grid.forbids-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListForbidsTextMetadataAndRunsClean() {
        val rule = DeepListForbidsTextRule
        assertEquals("deep.list.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListForbidsLabelMetadataAndRunsClean() {
        val rule = DeepListForbidsLabelRule
        assertEquals("deep.list.forbids-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScrollForbidsTextMetadataAndRunsClean() {
        val rule = DeepScrollForbidsTextRule
        assertEquals("deep.scroll.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScrollForbidsLabelMetadataAndRunsClean() {
        val rule = DeepScrollForbidsLabelRule
        assertEquals("deep.scroll.forbids-label", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScaffoldForbidsTextMetadataAndRunsClean() {
        val rule = DeepScaffoldForbidsTextRule
        assertEquals("deep.scaffold.forbids-text", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScaffoldForbidsCheckedMetadataAndRunsClean() {
        val rule = DeepScaffoldForbidsCheckedRule
        assertEquals("deep.scaffold.forbids-checked", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConflictWidthFillMaxWidthMetadataAndRunsClean() {
        val rule = DeepConflictWidthFillMaxWidthRule
        assertEquals("deep.conflict.width-fill-max-width", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConflictHeightFillMaxHeightMetadataAndRunsClean() {
        val rule = DeepConflictHeightFillMaxHeightRule
        assertEquals("deep.conflict.height-fill-max-height", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConflictVisibleOnClickMetadataAndRunsClean() {
        val rule = DeepConflictVisibleOnClickRule
        assertEquals("deep.conflict.visible-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConflictEnabledOnClickMetadataAndRunsClean() {
        val rule = DeepConflictEnabledOnClickRule
        assertEquals("deep.conflict.enabled-on-click", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConflictOpacityVisibleMetadataAndRunsClean() {
        val rule = DeepConflictOpacityVisibleRule
        assertEquals("deep.conflict.opacity-visible", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConflictMinWidthMaxWidthMetadataAndRunsClean() {
        val rule = DeepConflictMinWidthMaxWidthRule
        assertEquals("deep.conflict.min-width-max-width", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleConflictMinHeightMaxHeightMetadataAndRunsClean() {
        val rule = DeepConflictMinHeightMaxHeightRule
        assertEquals("deep.conflict.min-height-max-height", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextUniqueTextMetadataAndRunsClean() {
        val rule = DeepTextUniqueTextRule
        assertEquals("deep.text.unique-text", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleButtonUniqueLabelMetadataAndRunsClean() {
        val rule = DeepButtonUniqueLabelRule
        assertEquals("deep.button.unique-label", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleChipUniqueLabelMetadataAndRunsClean() {
        val rule = DeepChipUniqueLabelRule
        assertEquals("deep.chip.unique-label", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListItemUniqueTitleMetadataAndRunsClean() {
        val rule = DeepListItemUniqueTitleRule
        assertEquals("deep.list-item.unique-title", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTabsUniqueLabelMetadataAndRunsClean() {
        val rule = DeepTabsUniqueLabelRule
        assertEquals("deep.tabs.unique-label", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleImageUniqueSrcMetadataAndRunsClean() {
        val rule = DeepImageUniqueSrcRule
        assertEquals("deep.image.unique-src", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleIconUniqueIconMetadataAndRunsClean() {
        val rule = DeepIconUniqueIconRule
        assertEquals("deep.icon.unique-icon", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTextFieldUniqueLabelMetadataAndRunsClean() {
        val rule = DeepTextFieldUniqueLabelRule
        assertEquals("deep.text-field.unique-label", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yTextContrastMetadataAndRunsClean() {
        val rule = DeepTextContrastRule
        assertEquals("deep.a11y.text-contrast", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yButtonContrastMetadataAndRunsClean() {
        val rule = DeepButtonContrastRule
        assertEquals("deep.a11y.button-contrast", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yChipContrastMetadataAndRunsClean() {
        val rule = DeepChipContrastRule
        assertEquals("deep.a11y.chip-contrast", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yListItemContrastMetadataAndRunsClean() {
        val rule = DeepListItemContrastRule
        assertEquals("deep.a11y.list-item-contrast", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleA11yTopBarContrastMetadataAndRunsClean() {
        val rule = DeepTopBarContrastRule
        assertEquals("deep.a11y.top-bar-contrast", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.ACCESSIBILITY, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScaffoldSlotsMetadataAndRunsClean() {
        val rule = DeepScaffoldSlotRule
        assertEquals("deep.scaffold.slots", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleCardSlotsMetadataAndRunsClean() {
        val rule = DeepCardSlotRule
        assertEquals("deep.card.slots", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDialogSlotsMetadataAndRunsClean() {
        val rule = DeepDialogSlotRule
        assertEquals("deep.dialog.slots", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleListItemSlotsMetadataAndRunsClean() {
        val rule = DeepListItemSlotRule
        assertEquals("deep.list-item.slots", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleTopBarSlotsMetadataAndRunsClean() {
        val rule = DeepTopBarSlotRule
        assertEquals("deep.top-bar.slots", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDocumentHasScreenMetadataAndRunsClean() {
        val rule = DeepDocumentHasScreenRule
        assertEquals("deep.document.has-screen", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDocumentNameMetadataAndRunsClean() {
        val rule = DeepDocumentNameRule
        assertEquals("deep.document.name", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScreenRouteFormatMetadataAndRunsClean() {
        val rule = DeepScreenRouteRule
        assertEquals("deep.screen.route-format", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScreenRouteUniqueMetadataAndRunsClean() {
        val rule = DeepScreenRouteUniqueRule
        assertEquals("deep.screen.route-unique", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.CROSS_NODE, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScreenNameUniqueMetadataAndRunsClean() {
        val rule = DeepScreenNameUniqueRule
        assertEquals("deep.screen.name-unique", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentNameCaseMetadataAndRunsClean() {
        val rule = DeepComponentNameRule
        assertEquals("deep.component.name-case", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleComponentParamNamingMetadataAndRunsClean() {
        val rule = DeepComponentParamRule
        assertEquals("deep.component.param-naming", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleResourceNameMetadataAndRunsClean() {
        val rule = DeepResourceNameRule
        assertEquals("deep.resource.name", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleThemeTokenNamingMetadataAndRunsClean() {
        val rule = DeepThemeTokenNamingRule
        assertEquals("deep.theme.token-naming", rule.code)
        assertEquals(DeepSeverity.INFO, rule.severity)
        assertEquals(DeepRuleCategory.NAMING, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDocumentDuplicateIdsMetadataAndRunsClean() {
        val rule = DeepDuplicateNodeIdRule
        assertEquals("deep.document.duplicate-ids", rule.code)
        assertEquals(DeepSeverity.ERROR, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleDocumentUnknownKindMetadataAndRunsClean() {
        val rule = DeepUnknownKindRule
        assertEquals("deep.document.unknown-kind", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun ruleScreenEmptyMetadataAndRunsClean() {
        val rule = DeepEmptyScreenRule
        assertEquals("deep.screen.empty", rule.code)
        assertEquals(DeepSeverity.WARNING, rule.severity)
        assertEquals(DeepRuleCategory.STRUCTURAL, rule.category)
        assertTrue(rule.title.isNotBlank())
        assertTrue(rule.rationale.isNotBlank())
        val sampleFindings = rule.check(DeepFixtures.sampleDocument())
        assertTrue(sampleFindings.all { it.code == rule.code })
        val emptyFindings = rule.check(MtDocument(MtId("empty"), "Empty"))
        assertTrue(emptyFindings.all { it.code == rule.code })
    }

    @Test
    fun catalogCodesAreUnique() {
        val codes = DeepValidator.allRules().map { it.code }
        assertEquals(codes.size, codes.distinct().size)
        assertTrue(codes.size >= 350)
    }

    @Test
    fun validatorRunsEveryRuleOnSample() {
        val report = DeepValidator.run(DeepFixtures.sampleDocument())
        assertEquals(DeepValidator.allRules().size, report.rulesRun)
        assertTrue(report.nodesChecked > 5)
        assertTrue(report.score() in 0..100)
    }
}
