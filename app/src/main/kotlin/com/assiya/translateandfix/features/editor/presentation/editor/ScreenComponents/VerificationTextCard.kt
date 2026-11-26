package com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.assiya.translateandfix.R
import com.assiya.translateandfix.common.theme.AssiyaTheme
import com.assiya.translateandfix.core.domain.model.MisspelledWord

/**
 * Purpose: Interactive verification card highlighting misspelled words with tap-to-fix links,
 * an Edit button to return to free editing, and a compact Copy button for the corrected text.
 * Usage: Displayed in EditorScreen when EditorMode is VERIFY.
 * Key UI elements: VerificationHeader, Copy IconButton, Edit TextButton, AnnotatedString Text.
 * Used In: EditorScreen.
 */
@Composable
fun VerificationTextCard(
    text: String,
    misspelledWords: List<MisspelledWord>,
    isCheckingSpelling: Boolean,
    onWordClick: (MisspelledWord) -> Unit,
    onEditClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val highlightColor = AssiyaTheme.extendedColors.misspelledHighlight
    val underlineColor = AssiyaTheme.extendedColors.misspelledUnderline
    val annotatedText = remember(text, misspelledWords, highlightColor, underlineColor) {
        buildHighlightedText(
            text = text,
            misspelledWords = misspelledWords,
            highlightColor = highlightColor,
            underlineColor = underlineColor,
            onWordClick = onWordClick
        )
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VerificationHeader(
                issueCount = misspelledWords.size,
                isCheckingSpelling = isCheckingSpelling,
                onEditClick = onEditClick,
                onCopyClick = onCopyClick
            )
            if (isCheckingSpelling) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            HorizontalDivider()
            Text(
                text = annotatedText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verificationAnnotatedText")
            )
        }
    }
}

@Composable
private fun VerificationHeader(
    issueCount: Int,
    isCheckingSpelling: Boolean,
    onEditClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(id = R.string.editor_verification_title),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onCopyClick,
                modifier = Modifier.testTag("copyFixedTextButton")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = stringResource(id = R.string.editor_copy_fixed_cd)
                )
            }
            TextButton(
                onClick = onEditClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("editModeButton")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(id = R.string.editor_edit_button),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        IssueCountBadge(issueCount = issueCount, isChecking = isCheckingSpelling)
    }
}

@Composable
private fun IssueCountBadge(
    issueCount: Int,
    isChecking: Boolean,
    modifier: Modifier = Modifier
) {
    val label = when {
        isChecking -> stringResource(id = R.string.editor_checking_spelling)
        issueCount == 0 -> stringResource(id = R.string.editor_no_issues)
        issueCount == 1 -> stringResource(id = R.string.editor_issues_count_one)
        else -> stringResource(id = R.string.editor_issues_count_plural, issueCount)
    }

    val containerColor = if (issueCount == 0 && !isChecking) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = if (issueCount == 0 && !isChecking) {
        AssiyaTheme.extendedColors.successText
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

private fun buildHighlightedText(
    text: String,
    misspelledWords: List<MisspelledWord>,
    highlightColor: Color,
    underlineColor: Color,
    onWordClick: (MisspelledWord) -> Unit
): AnnotatedString {
    return buildAnnotatedString {
        append(text)
        misspelledWords.forEachIndexed { index, issue ->
            if (issue.startIndex >= 0 && issue.endIndex <= text.length && issue.startIndex < issue.endIndex) {
                addStyle(
                    style = SpanStyle(
                        background = highlightColor,
                        color = underlineColor,
                        fontWeight = FontWeight.Medium,
                        textDecoration = TextDecoration.Underline
                    ),
                    start = issue.startIndex,
                    end = issue.endIndex
                )
                addLink(
                    clickable = LinkAnnotation.Clickable(
                        tag = "misspelled_$index",
                        linkInteractionListener = { onWordClick(issue) }
                    ),
                    start = issue.startIndex,
                    end = issue.endIndex
                )
            }
        }
    }
}
