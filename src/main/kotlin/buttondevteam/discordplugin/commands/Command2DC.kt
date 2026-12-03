package buttondevteam.discordplugin.commands

import buttondevteam.discordplugin.DiscordPlugin
import buttondevteam.lib.chat.Command2
import buttondevteam.lib.chat.commands.SubcommandData
import com.github.shynixn.mccoroutine.bukkit.launch
import discord4j.core.`object`.command.ApplicationCommandOption
import discord4j.core.`object`.entity.ApplicationInfo
import discord4j.core.`object`.entity.Guild
import discord4j.discordjson.json.ApplicationCommandOptionData
import discord4j.discordjson.json.ApplicationCommandRequest
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlin.math.min

class Command2DC : Command2<ICommand2DC, Command2DCSender>('/', false) {
    private lateinit var app: ApplicationInfo
    private lateinit var server: Guild

    override fun registerCommand(command: ICommand2DC) {
        DiscordPlugin.plugin.launch {
            if (!this@Command2DC::app.isInitialized) app = DiscordPlugin.dc.applicationInfo.awaitFirst()
            if (!this@Command2DC::server.isInitialized) server = DiscordPlugin.plugin.mainServer
            registerCommand(command, app.id.asLong(), server.id.asLong())
        }
    }

    private suspend fun registerCommand(command: ICommand2DC, appId: Long, guildId: Long) {
        val mainNode = super.registerCommandSuper(command) //Needs to be configurable for the helps
        // TODO: Go through all subcommands and register them
        val helpText = mainNode[0].data.getHelpText()
        val description = when {
            helpText.size > 1 -> helpText[1]
            helpText.size == 1 -> helpText[0]
            else -> ""
        }.let { it.substring(0..<min(100, it.length)) }
        val greetCmdRequest = ApplicationCommandRequest.builder()
            .name(mainNode[0].name)
            .description(description)
            // TODO: Implement options
            .addOption(
                ApplicationCommandOptionData.builder()
                    .name("name")
                    .description("Your name")
                    .type(ApplicationCommandOption.Type.STRING.value)
                    .required(true)
                    .build()
            ).build()
        val service = DiscordPlugin.dc.restClient.applicationService
        service.createGuildApplicationCommand(appId, guildId, greetCmdRequest).awaitFirstOrNull()
    }

    override fun hasPermission(sender: Command2DCSender, data: SubcommandData<ICommand2DC, Command2DCSender>): Boolean {
        //return !command.isModOnly() || sender.getMessage().getAuthor().hasRole(DiscordPlugin.plugin.modRole().get()); //TODO: modRole may be null; more customisable way?
        return true
    }
}