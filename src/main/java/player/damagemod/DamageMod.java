package player.damagemod;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class DamageMod extends JavaPlugin implements Listener {
    private NamespacedKey key;

    @Override
    public void onEnable() {
        this.key = new NamespacedKey(this, "reaper_blade");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) return true;
        if (!player.hasPermission("damage.give")) return true;

        ItemStack blade = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = blade.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Клинок Жнеца", NamedTextColor.RED));
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            blade.setItemMeta(meta);
        }
        player.getInventory().addItem(blade);
        return true;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player p)) return;
        if (!isSpecial(p.getInventory().getItemInMainHand())) return;

        Entity victim = e.getEntity();
        if (victim.hasMetadata("marked")) {
            e.setDamage(e.getDamage() * 1.2);
            p.sendMessage(Component.text("Урон увеличен по метке!", NamedTextColor.GOLD));
        } else {
            victim.setMetadata("marked", new FixedMetadataValue(this, true));
            p.sendMessage(Component.text("Метка наложена!", NamedTextColor.RED));
        }
    }

    private boolean isSpecial(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }
}