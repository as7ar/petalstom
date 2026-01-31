package kr.astar.petalstom

import net.minestom.server.Auth
import net.minestom.server.MinecraftServer
import net.minestom.server.coordinate.Pos
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent
import net.minestom.server.extras.lan.OpenToLAN
import net.minestom.server.extras.lan.OpenToLANConfig
import net.minestom.server.extras.mojangAuth.MojangCrypt
import net.minestom.server.instance.LightingChunk
import net.minestom.server.instance.block.Block
import net.minestom.server.world.Difficulty
import java.io.File
import java.util.*

fun main(vararg args: String) {
    val props = loadProperties()

    val isProxy = props.getProperty("enable-proxy").toBooleanStrictOrNull() ?: run {
        println("invalid value")
        return
    }
    val proxyType = props.getProperty("proxy-type")
    val secret = props.getProperty("proxy-secret")
    val auth = (when (proxyType) {
        "velocity" -> Auth.Velocity.secretKey(secret)
        "bungee" -> Auth.Bungee(setOf(
            secret.split("/")[0], secret.split("/")[1]
        ))

        else -> {
            println("invalid proxy type")
            return
        }
    }) as Auth?
    val minecraftServer = MinecraftServer.init(
        if (isProxy) auth else Auth.Online(MojangCrypt.generateKeyPair())
    )

    val instance= MinecraftServer.getInstanceManager()
    val instanceContainer = instance.createInstanceContainer()
    val globalEventHandler = MinecraftServer.getGlobalEventHandler()

    instanceContainer.apply {
        setGenerator {
            it.modifier().fillHeight(0, 40, Block.fromBlockId(1))
        }

        setChunkSupplier(::LightingChunk)
    }

    globalEventHandler.addListener(AsyncPlayerConfigurationEvent::class.java) { event->
        val player = event.player
        event.spawningInstance=instanceContainer
        player.respawnPoint= Pos(0.0, 42.0, 0.0)
    }

    val serverIp = props.getProperty("server-ip")
    val serverPort = props.getProperty("server-port").toIntOrNull() ?: run {
        println("server port is empty")
        return
    }

    MinecraftServer.setBrandName(props.getProperty("brand"))
    MinecraftServer.setDifficulty(Difficulty.valueOf(props.getProperty("difficulty").uppercase()))

    val connectionManager = MinecraftServer.getConnectionManager()


    minecraftServer.start(serverIp, serverPort)
    OpenToLAN.open(OpenToLANConfig().apply {
        this.port(serverPort)
    })
}

fun parseArg(args: Array<String>, key: String): String? {
    val index = args.indexOf(key)
    if (index == -1) return null
    if (index + 1 >= args.size) error("$key 값 없음")
    return args[index + 1]
}


fun loadProperties(path:String = ""): Properties {
    val configFile = File(path, "server.properties")

    if (!configFile.exists()) {
        val stream = object {}.javaClass.classLoader
            .getResourceAsStream("server.properties")
            ?: error("default server.properties is empty")

        configFile.outputStream().use { out ->
            stream.copyTo(out)
        }
    }

    return Properties().apply {
        configFile.inputStream().use { load(it) }
    }
}