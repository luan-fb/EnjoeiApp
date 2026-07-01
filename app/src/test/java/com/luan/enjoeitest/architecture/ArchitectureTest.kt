package com.luan.enjoeitest.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

class ArchitectureTest {

    private val projectFiles = Konsist.scopeFromProject().files

    @Test
    fun `domain layer does not depend on android or androidx`() {
        projectFiles
            .withPackage("com.luan.enjoeitest.domain..")
            .assertFalse { file ->
                file.hasImport { import ->
                    import.name.startsWith("android.") || import.name.startsWith("androidx.")
                }
            }
    }

    @Test
    fun `domain layer does not depend on data layer`() {
        projectFiles
            .withPackage("com.luan.enjoeitest.domain..")
            .assertFalse { file ->
                file.hasImport { import ->
                    import.name.startsWith("com.luan.enjoeitest.data.")
                }
            }
    }

    @Test
    fun `domain layer does not depend on presentation layer`() {
        projectFiles
            .withPackage("com.luan.enjoeitest.domain..")
            .assertFalse { file ->
                file.hasImport { import ->
                    import.name.startsWith("com.luan.enjoeitest.presentation.")
                }
            }
    }

    @Test
    fun `domain layer does not depend on external infrastructure frameworks`() {
        projectFiles
            .withPackage("com.luan.enjoeitest.domain..")
            .assertFalse { file ->
                file.hasImport { import ->
                    import.name.startsWith("retrofit2.") ||
                        import.name.startsWith("okhttp3.") ||
                        import.name.startsWith("kotlinx.serialization.") ||
                        import.name.startsWith("coil.") ||
                        import.name.startsWith("coil3.")
                }
            }
    }

    @Test
    fun `presentation layer does not depend on data layer directly`() {
        projectFiles
            .withPackage("com.luan.enjoeitest.presentation..")
            .assertFalse { file ->
                file.hasImport { import ->
                    import.name.startsWith("com.luan.enjoeitest.data.")
                }
            }
    }
}
