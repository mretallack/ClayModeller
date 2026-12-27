package uk.org.retallack.claymodeler

import android.content.Context
import android.content.SharedPreferences
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify

class SettingsStoreTest : FunSpec({

    fun contextWith(prefs: SharedPreferences): Context {
        val context = mockk<Context>()
        every { context.applicationContext } returns context
        every { context.getSharedPreferences(SettingsStore.PREFS_NAME, Context.MODE_PRIVATE) } returns prefs
        return context
    }

    test("symmetry defaults to ON when no setting is saved") {
        val prefs = mockk<SharedPreferences>()
        every { prefs.getBoolean(SettingsStore.KEY_SYMMETRY_ENABLED, true) } returns true

        val store = SettingsStore(contextWith(prefs))

        store.symmetryEnabled shouldBe true
    }

    test("saved OFF symmetry is read back") {
        val prefs = mockk<SharedPreferences>()
        every { prefs.getBoolean(SettingsStore.KEY_SYMMETRY_ENABLED, true) } returns false

        val store = SettingsStore(contextWith(prefs))

        store.symmetryEnabled shouldBe false
    }

    test("setting symmetry saves it to preferences") {
        val editor = mockk<SharedPreferences.Editor>()
        every { editor.putBoolean(SettingsStore.KEY_SYMMETRY_ENABLED, false) } returns editor
        every { editor.apply() } just Runs
        val prefs = mockk<SharedPreferences>()
        every { prefs.edit() } returns editor

        val store = SettingsStore(contextWith(prefs))
        store.symmetryEnabled = false

        verify { editor.putBoolean(SettingsStore.KEY_SYMMETRY_ENABLED, false) }
        verify { editor.apply() }
    }
})
