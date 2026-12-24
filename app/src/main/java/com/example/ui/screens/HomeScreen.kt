package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Team
import com.example.ui.EflUiState
import com.example.ui.matchTime
import java.util.*

private val navy = Color(0xFF082F40)
private val mint = Color(0xFF9AF1D3)
private val lime = Color(0xFFC4F568)

@Composable
fun HomeScreen(season: String, state: EflUiState, baseUrl: String, open: (String) -> Unit,
               archive: () -> Unit, modifier: Modifier = Modifier) {
    val teams = remember(state.teams) { state.teams.associateBy { it.id } }
    val scores = remember(state.results) { state.results.associateBy { it.fixture.firstOrNull() } }
    val fixtures = remember(state.fixtures) {
        state.fixtures.sortedBy { matchTime(it.match_date)?.time ?: Long.MIN_VALUE }
    }
    val latest = fixtures.lastOrNull { it.id in scores }
    val next = fixtures.firstOrNull { it.id !in scores && (matchTime(it.match_date)?.time ?: 0) > System.currentTimeMillis() }
        ?: fixtures.firstOrNull { it.id !in scores && matchTime(it.match_date) == null }
    val featured = next ?: latest
    val score = featured?.let { scores[it.id] }
    val table = state.standings.takeIf { rows -> rows.any { it.played > 0 } }.orEmpty()
    val accent = MaterialTheme.colorScheme.primary
    LazyColumn(modifier.fillMaxSize().testTag("league_feed"),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                .background(Brush.linearGradient(listOf(navy, Color(0xFF07544E), Color(0xFF087365))))
                .testTag("welcome_jumbotron_card")) {
                Canvas(Modifier.matchParentSize()) {
                    val center = Offset(size.width * 1.05f, size.height * .18f)
                    for (i in 1..4) drawCircle(mint.copy(alpha = .1f), size.width * .13f * i,
                        center, style = Stroke(1.5.dp.toPx()))
                    drawLine(mint.copy(alpha = .09f), Offset(size.width * .77f, 0f),
                        Offset(size.width * .77f, size.height), 2.dp.toPx())
                }
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SportsSoccer, null, tint = lime, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (season == "4") "SEASON 4   /   ARCHIVE" else "SEASON $season   /   JU",
                            color = lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    }
                    if (featured != null) {
                        Text(if (next != null) "Next match" else "Latest result",
                            style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Club(teams[featured.team1.firstOrNull()], baseUrl, Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (score == null) "VS" else "${score.score1} – ${score.score2}",
                                    fontSize = 29.sp, color = Color.White, fontWeight = FontWeight.Black)
                                if (score?.t1_pen_score != null && score.t2_pen_score != null &&
                                    score.t1_pen_score + score.t2_pen_score > 0) {
                                    Text("Pens ${score.t1_pen_score.toInt()}–${score.t2_pen_score.toInt()}", color = mint, fontSize = 12.sp)
                                }
                            }
                            Club(teams[featured.team2.firstOrNull()], baseUrl, Modifier.weight(1f))
                        }
                        Text(listOfNotNull(featured.match_type?.takeIf(String::isNotBlank),
                            formatMatchDate(featured.match_date)).joinToString("  ·  "), color = mint, fontSize = 13.sp)
                    } else {
                        Text("English Football\nLeague", fontSize = 32.sp, lineHeight = 36.sp,
                            fontWeight = FontWeight.Black, color = Color.White, letterSpacing = (-.6).sp)
                        Text(when {
                            state.refreshing -> "Updating league information…"
                            state.errorMessage != null -> "Pull down to reconnect to the league."
                            season == "5" -> "The next fixture will appear here when the schedule is published."
                            else -> "Explore the squads and standings from this season."
                        }, color = Color(0xFFD5F7F1), fontSize = 14.sp, lineHeight = 20.sp)
                    }
                    Button(onClick = { open(if (featured == null) "teams" else if (score == null) "fixtures" else "results") },
                        colors = ButtonDefaults.buttonColors(containerColor = lime, contentColor = navy),
                        modifier = Modifier.testTag("feature_action")) {
                        Text(if (featured == null) "Explore teams" else if (score == null) "View fixtures" else "All results", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(17.dp))
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                listOf(Triple("Teams", teams.size, "teams"), Triple("Players", state.players.size, "players"),
                    Triple("Results", state.results.size, "results")).forEach { (title, count, route) ->
                    Card(onClick = { open(route) }, modifier = Modifier.weight(1f).testTag(if (route == "teams") "view_teams_button" else route),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                        Column(Modifier.padding(14.dp)) {
                            Text(if (state.lastUpdated == 0L && count == 0) "–" else count.toString(),
                                color = accent, fontWeight = FontWeight.Black, fontSize = 24.sp)
                            Text(title, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Match centre", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = { open("fixtures") }) { Text("Schedule  →") }
            }
            if (table.isNotEmpty()) {
                Card(onClick = { open("table") }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row { Text("Top teams", Modifier.weight(1f), fontWeight = FontWeight.Bold); Text("P     GD     Pts", fontSize = 12.sp) }
                        table.take(3).forEachIndexed { i, row ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${i+1}", Modifier.width(23.dp), color = accent, fontWeight = FontWeight.Bold)
                                TeamLogo(row.team, baseUrl, size = 26.dp)
                                Text(row.team.tableDisplayName, Modifier.weight(1f).padding(horizontal = 8.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                listOf(row.played, row.gd, row.pts).forEachIndexed { j, n ->
                                    Text(n.toString(), Modifier.width(31.dp), textAlign = TextAlign.End, fontWeight = if (j == 2) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }
            } else if (season == "5") {
                OutlinedCard(onClick = archive, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, null, tint = accent)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text("Season 4 archive", fontWeight = FontWeight.Bold)
                            Text("Previous results, players and table", style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = accent)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { open("supporters") }, modifier = Modifier.weight(1f)) { Text("Supporters") }
                FilledTonalButton(onClick = { open("fpl") }, modifier = Modifier.weight(1f)) { Text("Fantasy league") }
            }
            if (state.lastUpdated > 0L) {
                val time = java.text.SimpleDateFormat("d MMM · h:mm a", Locale.ENGLISH).apply { timeZone = TimeZone.getTimeZone("Asia/Dhaka") }
                Text("Last updated " + time.format(Date(state.lastUpdated)) + " BDT", Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable private fun Club(team: Team?, url: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TeamLogo(team, url, size = 48.dp)
        Text(team?.displayName ?: "TBC", fontWeight = FontWeight.Bold, color = Color.White,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
    }
}
