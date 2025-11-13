package self.interview.pokdigimonencyclopedia.presentation.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.flow.StateFlow
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource
import self.interview.pokdigimonencyclopedia.presentation.theme.CreatureTypePalette
import self.interview.pokdigimonencyclopedia.presentation.theme.DigimonTypePalette
import self.interview.pokdigimonencyclopedia.presentation.theme.PokemonTypePalette
import self.interview.pokdigimonencyclopedia.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatureDetailScreen(
    stateFlow: StateFlow<CreatureDetailState>,
    onIntent: (CreatureDetailIntent) -> Unit,
    onBack: () -> Unit
) {
    val state by stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val creature = state.creature
    val retryLabel = stringResource(R.string.action_retry)
    val backContentDescription = stringResource(R.string.content_description_back)

    LaunchedEffect(state.errorMessage) {
        val error = state.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = error,
            actionLabel = retryLabel,
            withDismissAction = true,
            duration = SnackbarDuration.Short
        )
        onIntent(CreatureDetailIntent.ClearError)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = { Text(text = state.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = backContentDescription
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                creature != null -> {
                    CreatureDetailContent(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                        creatureId = creature.id,
                        headerTitle = creature.displayName,
                        description = creature.description,
                        imageUrl = creature.imageUrl,
                        types = creature.types,
                        attributes = creature.attributes,
                        facts = creature.facts.map { it.label to it.value },
                        source = state.source
                    )
                }

                else -> {
                    EmptyState(onRetry = { onIntent(CreatureDetailIntent.Retry) })
                }
            }
        }
    }
}

@Composable
private fun CreatureDetailContent(
    contentPadding: PaddingValues,
    creatureId: String,
    headerTitle: String,
    description: String?,
    imageUrl: String?,
    types: List<String>,
    attributes: List<String>,
    facts: List<Pair<String, String>>,
    source: CreatureSource
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = headerTitle,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = headerTitle,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = formatCreatureId(creatureId),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )

        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (types.isNotEmpty()) {
            ChipSection(
                title = stringResource(R.string.detail_section_types),
                chips = types,
                colorsProvider = { type ->
                    val palette: CreatureTypePalette = when (source) {
                        CreatureSource.POKEMON -> PokemonTypePalette.findByName(type)
                        CreatureSource.DIGIMON -> DigimonTypePalette.findByName(type)
                    }
                    val needsBorder = palette.backgroundColor == Color.White || palette.backgroundColor.alpha == 0f
                    ChipStyle(
                        containerColor = palette.backgroundColor,
                        labelColor = palette.contentColor,
                        hasBorder = needsBorder
                    )
                }
            )
        }

        if (attributes.isNotEmpty()) {
            ChipSection(
                title = stringResource(R.string.detail_section_attributes),
                chips = attributes,
                colorsProvider = {
                    ChipStyle(
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        hasBorder = true
                    )
                }
            )
        }

        if (facts.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_section_key_facts),
                        style = MaterialTheme.typography.titleMedium
                    )
                    facts.forEach { (label, value) ->
                        Column {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text = value, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipSection(
    title: String,
    chips: List<String>,
    colorsProvider: (@Composable (String) -> ChipStyle?)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            chips.forEach { chip ->
                val style = colorsProvider?.invoke(chip)
                val colors = style?.let {
                    AssistChipDefaults.assistChipColors(
                        containerColor = it.containerColor,
                        labelColor = it.labelColor
                    )
                } ?: AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    labelColor = MaterialTheme.colorScheme.onSurface
                )
                val border: BorderStroke? = when {
                    style == null -> BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline)
                    style.hasBorder -> BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline)
                    else -> null
                }
                AssistChip(
                    onClick = {},
                    label = { Text(text = chip) },
                    colors = colors,
                    border = border
                )
            }
        }
    }
}

private data class ChipStyle(
    val containerColor: Color,
    val labelColor: Color,
    val hasBorder: Boolean
)

private fun formatCreatureId(id: String): String {
    return if (id.all { it.isDigit() }) {
        "#${id.padStart(3, '0')}"
    } else {
        "#$id"
    }
}

@Composable
private fun EmptyState(
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.detail_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.detail_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
        )
        OutlinedButton(
            onClick = onRetry,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground
            )
        ) {
            Text(text = stringResource(R.string.detail_empty_button))
        }
    }
}

