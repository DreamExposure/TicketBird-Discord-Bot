package org.dreamexposure.ticketbird

import org.dreamexposure.ticketbird.config.Config
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.boot.webflux.autoconfigure.WebSessionIdResolverAutoConfiguration
import org.springframework.stereotype.Component
import java.lang.management.ManagementFactory
import java.time.Duration

@Component
@SpringBootApplication(exclude = [WebSessionIdResolverAutoConfiguration::class])
class TicketBird {
    companion object {
        fun getShardIndex(): Int {
            val k8sPodIndex = System.getenv("KUBERNETES_POD_INDEX")
            return k8sPodIndex?.toInt() ?: // Fall back to config
            Config.SHARD_INDEX.getInt()
        }

        fun getShardCount(): Int {
            val shardCount = System.getenv("SHARD_COUNT")
            return shardCount?.toInt() ?: //Fall back to config
            Config.SHARD_COUNT.getInt()
        }

        fun getUptime(): Duration {
            val mxBean = ManagementFactory.getRuntimeMXBean()

            val rawDuration = System.currentTimeMillis() - mxBean.startTime
            return Duration.ofMillis(rawDuration)
        }
    }
}

fun main(args: Array<String>) {
    Config.init()

    runApplication<TicketBird>(*args)
}