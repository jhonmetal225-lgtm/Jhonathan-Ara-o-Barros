package com.example.ui.mass

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MassLeafletRepository
import com.example.ui.theme.CormorantFontFamily

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MassScreen(
    modifier: Modifier = Modifier,
    viewModel: MassViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(state.currentPageIndex, state.selectedLeaflet?.pdfUrl) {
        zoomScale = 1f
        panOffset = Offset.Zero
    }

    fun clampLeafletPan(
        raw: Offset,
        scale: Float,
        viewportWidth: Float,
        viewportHeight: Float,
        baseWidth: Float,
        baseHeight: Float
    ): Offset {
        if (viewportWidth <= 0f || viewportHeight <= 0f || baseWidth <= 0f || baseHeight <= 0f) {
            return Offset.Zero
        }
        val scaledW = baseWidth * scale
        val scaledH = baseHeight * scale
        val clampedX = if (scaledW <= viewportWidth) {
            (viewportWidth - scaledW) / 2f
        } else {
            raw.x.coerceIn(viewportWidth - scaledW, 0f)
        }
        val clampedY = if (scaledH <= viewportHeight) {
            (viewportHeight - scaledH) / 2f
        } else {
            raw.y.coerceIn(viewportHeight - scaledH, 0f)
        }
        return Offset(clampedX, clampedY)
    }

    BackHandler(enabled = state.viewMode == MassViewMode.WEB_PORTAL && webViewRef?.canGoBack() == true) {
        webViewRef?.goBack()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
        ) {
            // Cabeçalho supercompacto para maximizar o espaço do folheto na página
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Folheto",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = CormorantFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = state.viewMode == MassViewMode.PDF_VIEWER,
                                onClick = { viewModel.setViewMode(MassViewMode.PDF_VIEWER) },
                                leadingIcon = {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                label = { Text("PDF", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(30.dp)
                            )
                            FilterChip(
                                selected = state.viewMode == MassViewMode.WEB_PORTAL,
                                onClick = { viewModel.setViewMode(MassViewMode.WEB_PORTAL) },
                                leadingIcon = {
                                    Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                label = { Text("Site", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(30.dp)
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { viewModel.loadLeaflets() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = "Atualizar folheto", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    val target = state.selectedLeaflet?.pdfUrl ?: MassLeafletRepository.ARQUIDIOCESE_FOLHETO_URL
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                                    }
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Abrir fora do app", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    if (state.leaflets.isNotEmpty() && state.viewMode == MassViewMode.PDF_VIEWER) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.leaflets, key = { it.pdfUrl }) { item ->
                                val selected = state.selectedLeaflet?.pdfUrl == item.pdfUrl
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.openLeafletPdf(item) },
                                    label = {
                                        Text(
                                            text = item.dateShortLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier
                                        .height(28.dp)
                                        .testTag("folheto_chip_${item.dateShortLabel}")
                                )
                            }
                        }
                    }
                }
            }

            if (state.viewMode == MassViewMode.WEB_PORTAL) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url?.toString() ?: return false
                                    if (url.lowercase().contains(".pdf")) {
                                        viewModel.openLeafletPdf(
                                            com.example.model.MassLeafletItem(
                                                title = "Folheto da Missa",
                                                subtitle = "Arquidiocese de Goiânia",
                                                pdfUrl = url,
                                                sourcePageUrl = MassLeafletRepository.ARQUIDIOCESE_FOLHETO_URL
                                            )
                                        )
                                        return true
                                    }
                                    return false
                                }
                            }
                            loadUrl(MassLeafletRepository.ARQUIDIOCESE_FOLHETO_URL)
                        }.also { webViewRef = it }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                when {
                    state.isLoadingList || state.isLoadingPdf -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (state.isLoadingList) "Buscando o folheto de domingo..."
                                else "Separando as páginas verticais do folheto...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    state.renderedPages.isNotEmpty() -> {
                        val totalPages = state.renderedPages.size
                        val currentPage = state.currentPageIndex.coerceIn(0, totalPages - 1)
                        val pageBitmap = state.renderedPages[currentPage]

                        Column(modifier = Modifier.fillMaxSize()) {
                            // Área principal maximizada: zoom focal sem cortes nem áreas em branco
                            val density = LocalDensity.current
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .clipToBounds()
                            ) {
                                val viewportW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                                val viewportH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                                val pageAspect = pageBitmap.height.toFloat() / pageBitmap.width.coerceAtLeast(1).toFloat()
                                val baseW = viewportW
                                val baseH = baseW * pageAspect
                                val baseWDp = with(density) { baseW.toDp() }
                                val baseHDp = with(density) { baseH.toDp() }
                                val effectivePan = clampLeafletPan(panOffset, zoomScale, viewportW, viewportH, baseW, baseH)

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(currentPage, viewportW, viewportH, baseW, baseH) {
                                            detectTapGestures(
                                                onDoubleTap = { tapOffset ->
                                                    if (zoomScale > 1.2f) {
                                                        zoomScale = 1f
                                                        panOffset = clampLeafletPan(Offset.Zero, 1f, viewportW, viewportH, baseW, baseH)
                                                    } else {
                                                        val targetScale = 2.2f
                                                        val ratio = targetScale / zoomScale
                                                        val curClamped = clampLeafletPan(panOffset, zoomScale, viewportW, viewportH, baseW, baseH)
                                                        val anchored = tapOffset - (tapOffset - curClamped) * ratio
                                                        zoomScale = targetScale
                                                        panOffset = clampLeafletPan(anchored, targetScale, viewportW, viewportH, baseW, baseH)
                                                    }
                                                }
                                            )
                                        }
                                        .pointerInput(currentPage, viewportW, viewportH, baseW, baseH) {
                                            detectTransformGestures { centroid, pan, zoom, _ ->
                                                val prevScale = zoomScale
                                                val nextScale = (prevScale * zoom).coerceIn(1f, 4f)
                                                val ratio = nextScale / prevScale
                                                val curClamped = clampLeafletPan(panOffset, prevScale, viewportW, viewportH, baseW, baseH)
                                                val nextPan = (centroid - (centroid - curClamped) * ratio) + pan
                                                zoomScale = nextScale
                                                panOffset = clampLeafletPan(nextPan, nextScale, viewportW, viewportH, baseW, baseH)
                                            }
                                        },
                                    contentAlignment = Alignment.TopStart
                                ) {
                                    Image(
                                        bitmap = pageBitmap.asImageBitmap(),
                                        contentDescription = "Página ${currentPage + 1} de $totalPages do folheto da missa",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier
                                            .requiredSize(width = baseWDp, height = baseHDp)
                                            .graphicsLayer {
                                                transformOrigin = TransformOrigin(0f, 0f)
                                                scaleX = zoomScale
                                                scaleY = zoomScale
                                                translationX = effectivePan.x
                                                translationY = effectivePan.y
                                            }
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Black.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Pág ${currentPage + 1}/$totalPages",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier
                                                .padding(end = 4.dp)
                                                .testTag("mass_page_indicator")
                                        )
                                        IconButton(
                                            onClick = {
                                                val prevScale = zoomScale
                                                val nextZoom = (prevScale - 0.35f).coerceIn(1f, 4f)
                                                val center = Offset(viewportW / 2f, viewportH / 2f)
                                                val curClamped = clampLeafletPan(panOffset, prevScale, viewportW, viewportH, baseW, baseH)
                                                val anchored = center - (center - curClamped) * (nextZoom / prevScale)
                                                zoomScale = nextZoom
                                                panOffset = clampLeafletPan(anchored, nextZoom, viewportW, viewportH, baseW, baseH)
                                            },
                                            enabled = zoomScale > 1.02f,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.ZoomOut,
                                                contentDescription = "Diminuir zoom",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${(zoomScale * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                        IconButton(
                                            onClick = {
                                                val prevScale = zoomScale
                                                val nextZoom = (prevScale + 0.35f).coerceIn(1f, 4f)
                                                val center = Offset(viewportW / 2f, viewportH / 2f)
                                                val curClamped = clampLeafletPan(panOffset, prevScale, viewportW, viewportH, baseW, baseH)
                                                val anchored = center - (center - curClamped) * (nextZoom / prevScale)
                                                zoomScale = nextZoom
                                                panOffset = clampLeafletPan(anchored, nextZoom, viewportW, viewportH, baseW, baseH)
                                            },
                                            enabled = zoomScale < 3.9f,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.ZoomIn,
                                                contentDescription = "Aumentar zoom",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        if (zoomScale > 1.02f) {
                                            IconButton(
                                                onClick = {
                                                    zoomScale = 1f
                                                    panOffset = clampLeafletPan(Offset.Zero, 1f, viewportW, viewportH, baseW, baseH)
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.FitScreen,
                                                    contentDescription = "Ajustar à tela",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Barra inferior compacta de navegação entre páginas
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.prevPage() },
                                        enabled = currentPage > 0,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .height(36.dp)
                                            .testTag("mass_prev_page_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = "Página anterior",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text("Anterior", style = MaterialTheme.typography.labelMedium)
                                    }

                                    LazyRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                    ) {
                                        items((0 until totalPages).toList()) { pageIdx ->
                                            FilterChip(
                                                selected = pageIdx == currentPage,
                                                onClick = { viewModel.goToPage(pageIdx) },
                                                label = { Text("${pageIdx + 1}", style = MaterialTheme.typography.labelSmall) },
                                                modifier = Modifier.height(30.dp)
                                            )
                                        }
                                    }

                                    FilledTonalButton(
                                        onClick = { viewModel.nextPage() },
                                        enabled = currentPage < totalPages - 1,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .height(36.dp)
                                            .testTag("mass_next_page_button")
                                    ) {
                                        Text("Próxima", style = MaterialTheme.typography.labelMedium)
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Próxima página",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PictureAsPdf,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = state.errorMessage ?: "Abra o portal oficial para visualizar o folheto de domingo.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { viewModel.setViewMode(MassViewMode.WEB_PORTAL) }) {
                                            Text("Abrir Site Oficial")
                                        }
                                        OutlinedButton(onClick = { viewModel.loadLeaflets() }) {
                                            Text("Tentar PDF")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
