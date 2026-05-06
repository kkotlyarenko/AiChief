package org.kkotlyarenko.aichief

import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
@Disabled("Requires external infrastructure that is not available in unit test runs")
class AiChiefApplicationTests {

    @Test
    fun contextLoads() {
    }

}
