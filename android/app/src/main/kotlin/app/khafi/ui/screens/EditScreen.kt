package app.khafi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.khafi.core.Dhikr
import app.khafi.core.Phase
import app.khafi.data.Design
import app.khafi.data.Material
import app.khafi.data.Phrases
import app.khafi.data.Tasbih
import app.khafi.feel.Touch
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.motion.Springs
import app.khafi.ui.motion.pressable
import app.khafi.ui.parts.IconButton
import app.khafi.ui.parts.Icons
import app.khafi.ui.parts.MainButton
import app.khafi.ui.parts.Segments
import app.khafi.ui.parts.TopBar
import app.khafi.ui.parts.Words
import app.khafi.ui.parts.fadeTop
import app.khafi.ui.strand.bead
import app.khafi.ui.strand.rememberBeads
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.KhafiTheme
import app.khafi.ui.theme.bead

private enum class Goal(val label: String, val count: Int?) { A("33", 33), B("99", 99), C("100", 100), Own("Own", 0), Free("Free", null) }

private const val MAX_TARGET = 10_000

/** Makes or changes a dhikr. The whole screen previews the chosen beads in Strand. */
@Composable
fun EditScreen(
    editing: Tasbih?,
    design: Design,
    dark: Boolean,
    nextId: () -> Long,
    onSave: (Tasbih) -> Unit,
    onRemove: (Tasbih) -> Unit,
    onBack: () -> Unit,
) {
    val first = editing?.dhikr?.phases?.first()
    val manyPhrases = (editing?.dhikr?.phases?.size ?: 1) > 1
    val arabicField = rememberTextFieldState(first?.arabic.orEmpty())
    val latinField = rememberTextFieldState(first?.latin.orEmpty())
    val meaningField = rememberTextFieldState(first?.meaning.orEmpty())
    val nameField = rememberTextFieldState(editing?.name.orEmpty())
    var material by rememberSaveable { mutableStateOf(editing?.material ?: Material.Lapis) }
    var goal by rememberSaveable {
        mutableStateOf(if (editing == null) Goal.A else Goal.entries.firstOrNull { it.count == first?.target } ?: Goal.Own)
    }
    val ownField = rememberTextFieldState(first?.target?.toString() ?: "300")
    val arabic = arabicField.text.trim().toString()
    val latin = latinField.text.trim().toString()
    val meaning = meaningField.text.trim().toString()
    val name = nameField.text.trim().toString()

    val target = if (goal == Goal.Own) ownField.text.toString().toIntOrNull() else goal.count
    val valid = manyPhrases || ((arabic.isNotBlank() || latin.isNotBlank()) && (goal == Goal.Free || (target ?: 0) in 1..MAX_TARGET))

    KhafiTheme(design, material, dark) {
        val type = Khafi.type
        val colors = Khafi.colors
        val scroll = rememberScrollState()
        Column(Modifier.fillMaxSize().background(colors.ground).imePadding()) {
            TopBar(if (editing == null) "New dhikr" else "Edit", onBack)
            Column(
                Modifier.weight(1f).fadeTop(scroll).verticalScroll(scroll).padding(bottom = 24.dp),
                Arrangement.spacedBy(28.dp),
            ) {
                BeadPicker(material) { material = it }

                if (!manyPhrases) {
                    Section("Words") {
                        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 24.dp), Arrangement.spacedBy(8.dp)) {
                            Phrases.all.forEach { phrase ->
                                val on = phrase.arabic == arabic
                                Box(
                                    Modifier
                                        .pressable(role = Role.RadioButton, touch = Touch.Select) {
                                            if (name.isBlank() || Phrases.all.any { it.latin == name }) nameField.setTextAndPlaceCursorAtEnd(phrase.latin)
                                            arabicField.setTextAndPlaceCursorAtEnd(phrase.arabic)
                                            latinField.setTextAndPlaceCursorAtEnd(phrase.latin)
                                            meaningField.setTextAndPlaceCursorAtEnd(phrase.meaning)
                                        }
                                        .semantics { selected = on }
                                        .heightIn(min = 48.dp)
                                        .clip(Khafi.look.control)
                                        .background(if (on) colors.accent else colors.surface)
                                        .padding(horizontal = 20.dp, vertical = 14.dp),
                                ) { Words(phrase.latin, type.label, color = if (on) colors.onAccent else colors.ink, maxLines = 1) }
                            }
                        }
                        Column(Modifier.padding(horizontal = 24.dp), Arrangement.spacedBy(12.dp)) {
                            Field(arabicField, "Arabic", type.arabic.copy(fontSize = 26.sp, lineHeight = 46.sp, textAlign = TextAlign.Start))
                            Field(latinField, "Transliteration", type.body)
                            Field(meaningField, "Meaning, if you like", type.body)
                        }
                    }
                    Section("Count") {
                        Column(Modifier.padding(horizontal = 24.dp), Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.clip(Khafi.look.control).background(colors.surface)) {
                                Segments(Goal.entries, goal, { it.label }, { goal = it })
                            }
                            AnimatedVisibility(goal == Goal.Own) { OwnTarget(ownField) }
                            if (goal == Goal.Free) Words("No end. You feel a set signal every 33.", type.body, color = colors.mute)
                        }
                    }
                }
                Section("Name") {
                    Box(Modifier.padding(horizontal = 24.dp)) { Field(nameField, latin.ifBlank { "After Fajr" }, type.body) }
                }
                if (editing != null) {
                    MainButton(
                        "Remove from home",
                        Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                        fill = colors.surface,
                        ink = colors.ink,
                    ) { onRemove(editing) }
                }
            }
            MainButton(
                "Save",
                Modifier.navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp).fillMaxWidth(),
                enabled = valid,
            ) {
                val phases = if (manyPhrases) {
                    editing!!.dhikr.phases
                } else {
                    listOf(Phase(arabic.ifBlank { latin }, latin, meaning, target.takeIf { goal != Goal.Free }))
                }
                onSave(
                    Tasbih(
                        dhikr = Dhikr(editing?.id ?: nextId(), name.ifBlank { latin.ifBlank { "My dhikr" } }, phases),
                        material = material,
                        builtIn = editing?.builtIn ?: false,
                    ),
                )
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Words(title, Khafi.type.heading, Modifier.padding(horizontal = 24.dp))
        content()
    }
}

@Composable
private fun BeadPicker(selected: Material, onSelect: (Material) -> Unit) {
    val colors = Khafi.colors
    val scroll = rememberScrollState()
    val step = with(LocalDensity.current) { 80.dp.toPx() }
    LaunchedEffect(selected) { scroll.animateScrollTo(((selected.ordinal - 1.8f) * step).toInt().coerceAtLeast(0), Springs.smooth()) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.horizontalScroll(scroll).padding(horizontal = 20.dp), Arrangement.spacedBy(4.dp)) {
            Material.entries.forEach { material ->
                val on = material == selected
                val beads = rememberBeads(material)
                val grow by animateFloatAsState(if (on) 1f else 0.74f, Springs.bouncy(), label = "bead")
                Canvas(
                    Modifier
                        .pressable(role = Role.RadioButton, touch = Touch.Land) { onSelect(material) }
                        .semantics {
                            this.selected = on
                            contentDescription = "${material.label} beads"
                        }
                        .size(76.dp),
                ) {
                    drawCircle(colors.ink, size.width * 0.47f * grow, alpha = ((grow - 0.74f) / 0.26f).coerceIn(0f, 1f), style = Stroke(2.dp.toPx()))
                    bead(beads, 1, center, size.width * 0.78f * grow, colors, material.bead)
                }
            }
        }
        Words(selected.label, Khafi.type.label, Modifier.padding(horizontal = 24.dp), color = colors.mute)
    }
}

@Composable
private fun OwnTarget(field: TextFieldState) {
    val haptics = LocalHaptics.current
    fun step(by: Int) {
        haptics.touch(Touch.Detent)
        field.setTextAndPlaceCursorAtEnd("${((field.text.toString().toIntOrNull() ?: 0) + by).coerceIn(1, MAX_TARGET)}")
    }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        IconButton(Icons.Minus, "One less", size = 56.dp, touch = null) { step(-1) }
        Field(
            field,
            "Count",
            Khafi.type.heading.copy(textAlign = TextAlign.Center),
            Modifier.weight(1f),
            KeyboardOptions(keyboardType = KeyboardType.Number),
        ) { if (length > 5 || !asCharSequence().all(Char::isDigit)) revertAllChanges() }
        IconButton(Icons.Plus, "One more", size = 56.dp, touch = null) { step(1) }
    }
}

@Composable
private fun Field(
    state: TextFieldState,
    placeholder: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    keyboard: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    filter: InputTransformation? = null,
) {
    val colors = Khafi.colors
    BasicTextField(
        state,
        modifier.fillMaxWidth(),
        inputTransformation = filter,
        textStyle = style.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.accentInk),
        keyboardOptions = keyboard,
        decorator = { field ->
            Box(
                Modifier.clip(Khafi.look.card).background(colors.surface).heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (state.text.isEmpty()) Words(placeholder, Khafi.type.body.copy(textAlign = style.textAlign), Modifier.fillMaxWidth(), color = colors.mute)
                Box(Modifier.fillMaxWidth(), propagateMinConstraints = true) { field() }
            }
        },
    )
}
