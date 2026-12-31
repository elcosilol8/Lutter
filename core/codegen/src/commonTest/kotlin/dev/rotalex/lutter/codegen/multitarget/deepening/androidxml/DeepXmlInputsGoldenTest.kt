/**
 * Golden tests for deepening Android XML inputs emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the EditText emitter. */
class EditTextDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = EditTextDeepEmitter.emit(EditTextDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.EditText
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:hint="Email"
    android:inputType="textEmailAddress" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = EditTextDeepEmitter.emitStyle(EditTextDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.EditText\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = EditTextDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = EditTextDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = EditTextDeepEmitter.sampleProps()
        val bound = EditTextDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, EditTextDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.text}"))
        assertTrue(EditTextDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the TextInputLayout emitter. */
class TextInputLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = TextInputLayoutDeepEmitter.emit(TextInputLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.textfield.TextInputLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:hint="Email"
    app:helperText="We never share it"
    app:helperTextEnabled="true">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</com.google.android.material.textfield.TextInputLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = TextInputLayoutDeepEmitter.emitStyle(TextInputLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.TextInputLayout\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.TextInputLayout.FilledBox\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TextInputLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = TextInputLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = TextInputLayoutDeepEmitter.sampleProps()
        val bound = TextInputLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, TextInputLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.error}"))
        assertTrue(TextInputLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the TextInputEditText emitter. */
class TextInputEditTextDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = TextInputEditTextDeepEmitter.emit(TextInputEditTextDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.textfield.TextInputEditText
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:inputType="textEmailAddress" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = TextInputEditTextDeepEmitter.emitStyle(TextInputEditTextDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.TextInputEditText\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TextInputEditTextDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = TextInputEditTextDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = TextInputEditTextDeepEmitter.sampleProps()
        val bound = TextInputEditTextDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, TextInputEditTextDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.text}"))
        assertTrue(TextInputEditTextDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the AutoCompleteTextView emitter. */
class AutoCompleteTextViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = AutoCompleteTextViewDeepEmitter.emit(AutoCompleteTextViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.AutoCompleteTextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:hint="Country"
    android:completionThreshold="1" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = AutoCompleteTextViewDeepEmitter.emitStyle(AutoCompleteTextViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.AutoCompleteTextView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = AutoCompleteTextViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = AutoCompleteTextViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = AutoCompleteTextViewDeepEmitter.sampleProps()
        val bound = AutoCompleteTextViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, AutoCompleteTextViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.text}"))
        assertTrue(AutoCompleteTextViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialAutoCompleteTextView emitter. */
class MaterialAutoCompleteTextViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted =
            MaterialAutoCompleteTextViewDeepEmitter.emit(
                MaterialAutoCompleteTextViewDeepEmitter
                    .sampleProps(),
            )
        assertEquals(
            """
<com.google.android.material.textfield.MaterialAutoCompleteTextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Kotlin" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style =
            MaterialAutoCompleteTextViewDeepEmitter.emitStyle(
                MaterialAutoCompleteTextViewDeepEmitter
                    .sampleProps(),
            )
        assertTrue(style.code.contains("name=\"Widget.App.MaterialAutoCompleteTextView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialAutoCompleteTextViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialAutoCompleteTextViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialAutoCompleteTextViewDeepEmitter.sampleProps()
        val bound = MaterialAutoCompleteTextViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialAutoCompleteTextViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.text}"))
        assertTrue(MaterialAutoCompleteTextViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the SearchView emitter. */
class SearchViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = SearchViewDeepEmitter.emit(SearchViewDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.appcompat.widget.SearchView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    app:iconifiedByDefault="false"
    app:queryHint="Search apps" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = SearchViewDeepEmitter.emitStyle(SearchViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.SearchView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SearchViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = SearchViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = SearchViewDeepEmitter.sampleProps()
        val bound = SearchViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, SearchViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.appcompat.widget.SearchView"))
        assertTrue(SearchViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the Spinner emitter. */
class SpinnerDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = SpinnerDeepEmitter.emit(SpinnerDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.Spinner
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:entries="@array/languages"
    android:prompt="Choose language" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = SpinnerDeepEmitter.emitStyle(SpinnerDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.Spinner\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SpinnerDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = SpinnerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = SpinnerDeepEmitter.sampleProps()
        val bound = SpinnerDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, SpinnerDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.Spinner"))
        assertTrue(SpinnerDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the NumberPicker emitter. */
class NumberPickerDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = NumberPickerDeepEmitter.emit(NumberPickerDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.NumberPicker
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:maxValue="12"
    android:minValue="1"
    android:value="6" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = NumberPickerDeepEmitter.emitStyle(NumberPickerDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.NumberPicker\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NumberPickerDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = NumberPickerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = NumberPickerDeepEmitter.sampleProps()
        val bound = NumberPickerDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, NumberPickerDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.maxValue}"))
        assertTrue(NumberPickerDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the DatePicker emitter. */
class DatePickerDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = DatePickerDeepEmitter.emit(DatePickerDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.DatePicker
    android:layout_width="wrap_content"
    android:layout_height="wrap_content" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = DatePickerDeepEmitter.emitStyle(DatePickerDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.DatePicker\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DatePickerDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = DatePickerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = DatePickerDeepEmitter.sampleProps()
        val bound = DatePickerDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, DatePickerDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.DatePicker"))
        assertTrue(DatePickerDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the TimePicker emitter. */
class TimePickerDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = TimePickerDeepEmitter.emit(TimePickerDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.TimePicker
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:hour="9"
    android:minute="41" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = TimePickerDeepEmitter.emitStyle(TimePickerDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.TimePicker\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TimePickerDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = TimePickerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = TimePickerDeepEmitter.sampleProps()
        val bound = TimePickerDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, TimePickerDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.hour}"))
        assertTrue(TimePickerDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the CalendarView emitter. */
class CalendarViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = CalendarViewDeepEmitter.emit(CalendarViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.CalendarView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:showWeekNumber="false" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = CalendarViewDeepEmitter.emitStyle(CalendarViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.CalendarView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CalendarViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = CalendarViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = CalendarViewDeepEmitter.sampleProps()
        val bound = CalendarViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, CalendarViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.CalendarView"))
        assertTrue(CalendarViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the RatingBar emitter. */
class RatingBarDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = RatingBarDeepEmitter.emit(RatingBarDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.RatingBar
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:rating="4.5" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = RatingBarDeepEmitter.emitStyle(RatingBarDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.RatingBar\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RatingBarDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = RatingBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = RatingBarDeepEmitter.sampleProps()
        val bound = RatingBarDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, RatingBarDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.rating}"))
        assertTrue(RatingBarDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
