package ru.citeck.idea.languageInjections

import com.intellij.json.psi.JsonProperty
import com.intellij.json.psi.JsonStringLiteral
import com.intellij.lang.injection.InjectedLanguageManager
import com.intellij.openapi.application.ApplicationManager
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.LightProjectDescriptor
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import ru.citeck.idea.artifacts.ArtifactsMetaLoader

class CiteckFormLanguageInjectorTest : BasePlatformTestCase() {

    companion object {
        private val DESCRIPTOR = LightProjectDescriptor()
    }

    override fun getProjectDescriptor(): LightProjectDescriptor = DESCRIPTOR

    fun testInjectsJavaScriptOnlyIntoScriptFieldsOfAForm() {
        ApplicationManager.getApplication().getService(ArtifactsMetaLoader::class.java)
        myFixture.addFileToProject(
            "pom.xml",
            "<project><parent><groupId>ru.citeck.ecos.eapps.project</groupId></parent></project>"
        )
        val form = myFixture.addFileToProject(
            "src/main/resources/app/artifacts/ui/form/test-form.json",
            """{"components":[{"type":"textfield","calculateValue":"1 + 2","label":"1 + 2"}]}"""
        )
        val literals = PsiTreeUtil.findChildrenOfType(form, JsonStringLiteral::class.java)
            .filter { it === (it.parent as? JsonProperty)?.value }
            .associateBy { (it.parent as JsonProperty).name }
        val injectionManager = InjectedLanguageManager.getInstance(project)

        val script = literals.getValue("calculateValue")
        val injected = injectionManager.getInjectedPsiFiles(script)?.single()?.first
        assertEquals("JavaScript", injected?.language?.id)
        assertEquals("1 + 2", injected?.text)
        assertTrue(injectionManager.getInjectedPsiFiles(literals.getValue("label")).isNullOrEmpty())
    }
}
