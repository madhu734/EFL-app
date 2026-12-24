package com.example

import com.example.ui.*
import com.example.ui.screens.formatMatchDate
import com.example.data.model.*
import com.example.data.api.RetrofitClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class LeagueDataTest {
    @Test fun kickoffInDhaka() {
        assertEquals("Sat, 16 May 2026 · 4:00 PM BDT", formatMatchDate("2026-05-16 10:00:00.000Z"))
        assertEquals(matchTime("2026-05-16T10:00:00Z"), matchTime("2026-05-16 10:00:00.000Z"))
        assertNull(matchTime("2026-02-31 09:00:00Z"))
        assertNull(matchTime(""))
    }
    @Test fun readsEveryPage() = runBlocking {
        val seen = mutableListOf<String>()
        val result = readPages("https://example.org?perPage=1") { url ->
            seen.add(url)
            PocketBaseResponse(listOf(seen.size), 3)
        }
        assertEquals(listOf(1,2,3), result)
        assertTrue(seen.last().endsWith("&page=3"))
    }
    @Test fun mapsPocketBaseRelations() {
        val moshi = RetrofitClient.moshi
        val match = moshi.adapter(Fixture::class.java).fromJson(
            """{"id":"f","team1":"a","team2":["b"],"match_date":null,"match_type":null}""")!!
        assertEquals(listOf("a"), match.team1)
        assertEquals(listOf("b"), match.team2)
        val mgr = moshi.adapter(FplUser::class.java).fromJson("""{"id":"m","squad":{"formation":"442"}}""")!!
        assertTrue(mgr.squad!!.contains("442"))
        assertEquals(2, moshi.adapter(Result::class.java).fromJson("""{"id":"r","t1_score":2,"t2_score":0}""")!!.score1)
    }
}
