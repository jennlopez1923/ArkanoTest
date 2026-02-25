package com.jenn.rickandmorty.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.ImageRequest
import com.jenn.rickandmorty.R
import com.jenn.rickandmorty.domain.model.Character
import com.jenn.rickandmorty.domain.model.CharacterStatus
import com.jenn.rickandmorty.presentation.characters.components.StatusBadge
import com.jenn.rickandmorty.presentation.components.ErrorView
import com.jenn.rickandmorty.presentation.components.PortalLoadingIndicator
import com.jenn.rickandmorty.presentation.theme.AliveGreen
import com.jenn.rickandmorty.presentation.theme.DeadRed
import com.jenn.rickandmorty.presentation.theme.DeepSpace
import com.jenn.rickandmorty.presentation.theme.PortalCyan
import com.jenn.rickandmorty.presentation.theme.RickGreen
import com.jenn.rickandmorty.presentation.theme.UnknownGray
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

private val trustAllManager = object : X509TrustManager {
    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
    override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
}

private val unsafeOkHttpClient = OkHttpClient.Builder()
    .sslSocketFactory(
        SSLContext.getInstance("TLS").apply {
            init(null, arrayOf<TrustManager>(trustAllManager), SecureRandom())
        }.socketFactory,
        trustAllManager
    )
    .hostnameVerifier { _, _ -> true }
    .build()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    onBack: () -> Unit,
    viewModel: CharacterDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = RickGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when (val state = uiState) {
            is DetailUiState.Loading -> PortalLoadingIndicator(modifier = Modifier.padding(padding))
            is DetailUiState.Error -> ErrorView(
                message = state.message,
                onRetry = viewModel::loadCharacter,
                modifier = Modifier.padding(padding)
            )
            is DetailUiState.Success -> CharacterDetail(
                character = state.character,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun CharacterDetail(character: Character, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val imageLoader = remember {
        ImageLoader.Builder(context)
            .okHttpClient(unsafeOkHttpClient)
            .memoryCache {
                MemoryCache.Builder(context).maxSizePercent(0.25).build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.05)
                    .build()
            }
            .crossfade(true)
            .build()
    }

    val glowColor = when (character.status) {
        CharacterStatus.ALIVE -> AliveGreen
        CharacterStatus.DEAD -> DeadRed
        CharacterStatus.UNKNOWN -> UnknownGray
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(200.dp)
                .background(
                    Brush.radialGradient(listOf(glowColor.copy(alpha = 0.3f), DeepSpace)),
                    CircleShape
                )
                .padding(6.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(character.imageUrl)
                    .crossfade(true)
                    .memoryCacheKey(character.id.toString())
                    .diskCacheKey(character.id.toString())
                    .build(),
                imageLoader = imageLoader,
                contentDescription = character.name,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_error_image),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = character.name,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        StatusBadge(status = character.status)
        Spacer(Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Character Info",
                    style = MaterialTheme.typography.titleMedium,
                    color = PortalCyan
                )
                Spacer(Modifier.height(12.dp))
                InfoRow(label = "Species", value = character.species)
                InfoRow(label = "Gender", value = character.gender)
                InfoRow(label = "Type", value = character.type)
                InfoRow(label = "Origin", value = character.origin)
                InfoRow(label = "Location", value = character.location)
                InfoRow(label = "Episodes", value = "${character.episodeCount} appearances", isLast = true)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String, isLast: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
    if (!isLast) {
        HorizontalDivider(color = MaterialTheme.colorScheme.surface)
    }
}