package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatholicBibleRepository
import com.example.model.BibleTestament
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Caminho da Graça", appName)
    assertEquals("Missa", context.getString(R.string.tab_missa))
  }

  @Test
  fun `catholic bible contains all 73 canonical books`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = CatholicBibleRepository(context)
    val books = repo.allCatholicBooks
    assertEquals(73, books.size)
    assertEquals(46, books.count { it.testament == BibleTestament.OLD })
    assertEquals(27, books.count { it.testament == BibleTestament.NEW })
    val names = books.map { it.name }.toSet()
    assertTrue(names.containsAll(listOf("Tobias", "Judite", "1 Macabeus", "2 Macabeus", "Sabedoria", "Eclesiástico", "Baruc")))
  }
}
