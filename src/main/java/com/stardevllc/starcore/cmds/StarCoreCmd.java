package com.stardevllc.starcore.cmds;

import com.stardevllc.minecraft.StarColors;
import com.stardevllc.minecraft.VersionModule;
import com.stardevllc.minecraft.actors.Actor;
import com.stardevllc.minecraft.actors.Actors;
import com.stardevllc.minecraft.colors.*;
import com.stardevllc.minecraft.command.StarCommand;
import com.stardevllc.minecraft.command.argument.type.StringArgument;
import com.stardevllc.minecraft.mojang.MojangAPI;
import com.stardevllc.minecraft.mojang.MojangProfile;
import com.stardevllc.minecraft.paginator.ChatPaginator;
import com.stardevllc.starcore.StarCore;
import com.stardevllc.starlib.converter.string.StringConverter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.*;

public class StarCoreCmd extends StarCommand<StarCore> {
    
    private ChatPaginator<Actor> actorPaginator;
    private ChatPaginator<MojangProfile> profilePaginator;
    
    private final Map<Object, Actor> actors;
    private final Map<UUID, MojangProfile> profiles;
    
    public StarCoreCmd(StarCore plugin) {
        super(plugin, "starcore", "Main command of StarCore", "starcore.command");
        
        this.actors = Actors.getActors().addContentMirror(new HashMap<>());
        this.profiles = MojangAPI.getProfiles().addContentMirror(new HashMap<>());
        
        this.actorPaginator = new ChatPaginator.Builder<Actor>()
                .header((paginator, actor) -> "&eList of Actors (&b" + ChatPaginator.DefaultVars.CURRENT_PAGE + "&e/&b" + ChatPaginator.DefaultVars.TOTAL_PAGES + "&e)")
                .footer((paginator, actor) -> {
                    if (paginator.getCurrentPage(actor) < paginator.getTotalPages()) {
                        return "&eNext Page: &b/starmclib actors list " + ChatPaginator.DefaultVars.NEXT_PAGE;
                    }
                    return "";
                })
                .lineFormat("  &8- &e" + ChatPaginator.DefaultVars.ELEMENT)
                .elements(actors.values())
                .elementsPerPage(7)
                .converter(new StringConverter<>() {
                    public String convertFrom(Actor actor) {
                        return actor.getClass().getSimpleName().replace("Actor", "") + ": " + actor.getName();
                    }
                })
                .build();
        
        this.profilePaginator = new ChatPaginator.Builder<MojangProfile>()
                .header((paginator, actor) -> "&eList of Mojang Profiles (&b" + ChatPaginator.DefaultVars.CURRENT_PAGE + "&e/&b" + ChatPaginator.DefaultVars.TOTAL_PAGES + "&e)")
                .footer((paginator, actor) -> {
                    if (paginator.getCurrentPage(actor) < paginator.getTotalPages()) {
                        return "&eNext Page: &b/starmclib profile list " + ChatPaginator.DefaultVars.NEXT_PAGE;
                    }
                    return "";
                })
                .lineFormat("  &8- &e" + ChatPaginator.DefaultVars.ELEMENT)
                .elements(profiles.values())
                .elementsPerPage(7)
                .converter(new StringConverter<>() {
                    public String convertFrom(MojangProfile profile) {
                        return profile.getName();
                    }
                })
                .build();
        
        StarColorsV2 colors = plugin.getColors();
        
        Component noPermMsg = colors.colorLegacy(plugin.getMessagesConfig().getString("command.nopermission"));
        createSubCommand(builder -> builder.name("reload")
                .description("Reloads the config file")
                .permission("starcore.command.reload")
                .noPermissionMessage(noPermMsg)
                .executor(context -> {
                    plugin.reload(false);
                    colors.coloredLegacy(context.sender(), "&aSuccessfully reloaded configs.");
                    return true;
                }));
        
        createSubCommand(builder -> builder.name("colors")
                .description("Manages the custom color codes")
                .permission("starcore.command.colors")
                .noPermissionMessage(noPermMsg)
                .subCommand(sb -> {
                    sb.name("list").description("Lists the current custom color codes and/or symbols");
                    sb.permission("starcore.command.colors.list");
                    sb.noPermissionMessage(noPermMsg);
                    sb.subCommand(ssb -> {
                        ssb.name("symbols").description("The list of symbols that can/are used by codes");
                        ssb.permission("starcore.command.colors.list.symbols");
                        ssb.noPermissionMessage(noPermMsg);
                        ssb.executor(context -> {
                            StringBuilder symbolBuilder = new StringBuilder();
                            for (Character c : StarColors.getPrefixSymbols()) {
                                symbolBuilder.append(StarColors.color("&b")).append(c).append(StarColors.color("&e, "));
                            }
                            String charList = symbolBuilder.toString().trim();
                            charList = charList.substring(0, charList.length() - 2);
                            colors.coloredLegacy(context.sender(), plugin.getMessagesConfig().getString("command.color.list.symbols") + charList);
                            return true;
                        });
                    });
                    
                    sb.subCommand(csb -> {
                        csb.name("codes").description("The list of custom codes");
                        csb.permission("starcore.command.colors.list.codes");
                        csb.noPermissionMessage(noPermMsg);
                        csb.executor(context -> {
                            colors.coloredLegacy(context.sender(), plugin.getMessagesConfig().getString("command.color.list.colors"));
                            StarColors.getCustomColors().forEach((code, color) -> context.sender().sendMessage(StarColors.color("  &8- &b") + code + "§8: §b" + color.getHex() + StarColors.color(" &8[&e" + color.getOwner().getName() + "&8]" + (!color.getPermission().isEmpty() ? " &8<&d" + color.getPermission() + "&8>" : ""))));
                            return true;
                        });
                    });
                })
                .subCommand(sb -> {
                    sb.name("add").permission("starcore.command.colors.add");
                    sb.description("Adds a custom color code");
                    sb.noPermissionMessage(noPermMsg);
                    sb.argument(0, StringArgument.of("code", "Code"));
                    sb.argument(1, StringArgument.of("hex", "Hex"));
                    sb.argument(2, StringArgument.of("permission", "Permission", "", true));
                    sb.executor(context -> {
                        CommandSender sender = context.sender();
                        String code = context.parsedArgs().get(0);
                        String hex = context.parsedArgs().get(1);
                        String permission;
                        if (context.parsedArgs().has(2)) {
                            permission = context.parsedArgs().get(2);
                        } else {
                            permission = "";
                        }
                        
                        if (ColorHandler.isSpigotColor(code)) {
                            colors.coloredLegacy(sender, plugin.getMessagesConfig().getString("command.color.add.cannot-override-spigot"));
                            return true;
                        }
                        
                        if (!ColorHandler.isValidCode(code)) {
                            colors.coloredLegacy(sender, plugin.getMessagesConfig().getString("command.color.add.invalid-code"));
                            return true;
                        }
                        
                        if (!ColorHandler.isValidHex(hex)) {
                            colors.coloredLegacy(sender, "&cThe color value you provided is not a valid HEX code.");
                            colors.coloredLegacy(sender, "&c  HEX values must match ALL of the following");
                            sender.sendMessage(colors.colorLegacy("&c    - First Character must be a ") + "#");
                            sender.sendMessage(colors.colorLegacy("&c    - The length must be 3 or 6 characters not including the ") + "#");
                            colors.coloredLegacy(sender, "&c    - Characters must be 0-9 and a-f (case insensitive)");
                            return true;
                        }
                        
                        StarColors.addCustomColor(new CustomColor(plugin).hexValue(hex).symbolCode(code).permission(permission));
                        sender.sendMessage(ChatColor.YELLOW + "You added " + ChatColor.AQUA + code + " " + ChatColor.YELLOW + "with the HEX Code " + ChatColor.AQUA + hex + ChatColor.YELLOW + " as a custom color.");
                        return true;
                    });
                })
                .subCommand(sb -> {
                    sb.name("remove").permission("starcore.command.colors.remove");
                    sb.description("Removes a custom color code");
                    sb.noPermissionMessage(noPermMsg);
                    sb.argument(0, StringArgument.of("code", "Code"));
                    sb.executor(context -> {
                        CommandSender sender = context.sender();
                        String code = context.parsedArgs().get(0);
                        if (StarColors.getCustomColor(code) == null) {
                            colors.coloredLegacy(sender, plugin.getMessagesConfig().getString("command.color.remove.not-registered"));
                            return true;
                        }
                        
                        StarColors.removeColor(code);
                        colors.coloredLegacy(sender, ((String) plugin.getMessagesConfig().get("command.color.remove.success")).replace("{OLDCODE}", code));
                        return true;
                    });
                }));
        
        createSubCommand(builder -> builder.name("modules")
                .description("Managing of StarCore modules")
                .permission("starcore.command.modules")
                .noPermissionMessage(noPermMsg)
                .subCommand(sb -> {
                    sb.name("listversions").description("Lists the version modules");
                    sb.permission("starcore.command.modules.listversions");
                    sb.noPermissionMessage(noPermMsg);
                    sb.executor(context -> {
                        CommandSender sender = context.sender();
                        colors.coloredLegacy(sender, "&eList of Version Modules. &cRed &emeans not loaded &aGreen &emeans loaded.");
                        for (VersionModule versionModule : plugin.getVersionModules()) {
                            String color = versionModule.isLoaded() ? "&a" : "&c";
                            colors.coloredLegacy(sender, "  &8- " + color + versionModule.getVersion().name());
                        }
                        return true;
                    });
                }));
        
        createSubCommand(builder -> builder.name("actors")
                .description("Actor management command")
                .permission("starcore.command.actors")
                .noPermissionMessage(noPermMsg)
                .subCommand(sb -> {
                    sb.name("list").description("List the actors that are registered");
                    sb.noPermissionMessage(noPermMsg);
                    sb.permission("starcore.command.actors.list");
                    sb.executor(context -> {
                        handlePaginator(context.args(), actorPaginator, Actors.create(context.sender()));
                        return true;
                    });
                })
                .subCommand(sb -> {
                    sb.name("sendmessage").aliases("sendmsg", "sm").description("Send a message to an actor");
                    sb.noPermissionMessage(noPermMsg);
                    sb.permission("starcore.command.actors.sendmessage");
                    sb.executor(context -> {
                        Actor senderActor = Actors.create(context.sender());
                        String[] args = context.args();
                        if (!(args.length > 1)) {
                            senderActor.sendColoredMessage("&cUsage: /starcore actors " + context.label() + " <actor> <message>");
                            return true;
                        }
                        
                        Actor target = Actors.create(args[0]);
                        if (target == null) {
                            senderActor.sendColoredMessage("&cYou provided an invalid actor identifier.");
                            return true;
                        }
                        
                        StringBuilder sb1 = new StringBuilder();
                        for (int i = 1; i < args.length; i++) {
                            sb1.append(args[i]);
                            if (i < args.length - 1) {
                                sb1.append(" ");
                            }
                        }
                        
                        target.sendColoredMessage(sb1.toString());
                        return true;
                    });
                    sb.completer(context -> {
                        List<String> completions = new ArrayList<>();
                        String[] args = context.args();
                        if (args.length == 1) {
                            for (Actor value : Actors.getActors().values()) {
                                completions.add(value.getName());
                            }
                            
                            completions.removeIf(a -> !a.toLowerCase().startsWith(args[0].toLowerCase()));
                        } else {
                            completions.add("<message>");
                        }
                        
                        return completions;
                    });
                }));
        
        createSubCommand(builder -> builder.name("profiles")
                .permission("starmclib.command.profiles")
                .noPermissionMessage(Component.text("You do not have permission to use that command.").color(NamedTextColor.RED))
                .description("Profile management command")
                .subCommand(sb -> {
                    sb.name("list").permission("starmclib.command.profiles.list").description("List the profiles");
                    sb.noPermissionMessage(Component.text("You do not have permission to use that command.").color(NamedTextColor.RED));
                    sb.executor(context -> {
                        handlePaginator(context.args(), profilePaginator, Actors.create(context.sender()));
                        return true;
                    });
                }));
    }
    
    private void handlePaginator(String[] args, ChatPaginator<?> paginator, Actor senderActor) {
        if (paginator.getTotalPages() == 0) {
            senderActor.sendColoredMessage("&cThere are no results to display.");
            return;
        }
        
        int page = 1;
        if (args.length > 0) {
            try {
                page = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                senderActor.sendColoredMessage("&cInvalid number for page argument.");
                return;
            }
        }
        
        paginator.display(senderActor, page);
    }
}
