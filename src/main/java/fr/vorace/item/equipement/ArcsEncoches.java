package fr.vorace.item.equipement;

import fr.vorace.item.VoraceItem;
import fr.vorace.item.definitions.ModeleObjet;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * La flèche dans l'arc bandé est celle que le joueur va tirer (retour d'Antoine du 29 nov. : « qu'on voie la flèche que
 * j'utilise dedans »). Un arc en 3D a une variante de ses tensions par munition qui a une « encoche » (GenerateurPack) ; elle
 * est choisie par la chaîne 0 de son custom_model_data, que cette tâche tient à jour sur l'arc en main : l'identifiant de la
 * munition que le jeu prendra (main gauche, main droite, puis le sac dans l'ordre), ou vide pour une flèche du jeu.
 *
 * <p>Rien ne change pendant qu'on bande l'arc : remplacer l'objet en main arrêterait le tir.</p>
 */
public final class ArcsEncoches implements Runnable {

    private final VoraceItem plugin;

    public ArcsEncoches(VoraceItem plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            if (p.isHandRaised()) continue;
            PlayerInventory inv = p.getInventory();
            mettreAJour(p, inv, EquipmentSlot.HAND);
            mettreAJour(p, inv, EquipmentSlot.OFF_HAND);
        }
    }

    private void mettreAJour(Player p, PlayerInventory inv, EquipmentSlot main) {
        ItemStack arc = inv.getItem(main);
        if (arc == null || arc.getType() != Material.BOW || !arc.hasItemMeta()) return;
        String id = plugin.exemplaires().modele(arc);
        ModeleObjet m = id == null ? null : plugin.catalogue().modele(id);
        if (m == null || m.apparence() == null || m.apparence().modele() == null) return;
        String voulue = encoche(fleche(inv));
        ItemMeta meta = arc.getItemMeta();
        CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
        List<String> chaines = new ArrayList<>(cmd.getStrings());
        String actuelle = chaines.isEmpty() ? "" : chaines.get(0);
        if (actuelle.equals(voulue)) return;
        if (chaines.isEmpty()) chaines.add(voulue); else chaines.set(0, voulue);
        cmd.setStrings(chaines);
        meta.setCustomModelDataComponent(cmd);
        arc.setItemMeta(meta);
        inv.setItem(main, arc);
    }

    /** La munition que le jeu prendra pour un tir : main gauche, main droite, puis le sac dans l'ordre. */
    private static ItemStack fleche(PlayerInventory inv) {
        if (estFleche(inv.getItemInOffHand())) return inv.getItemInOffHand();
        if (estFleche(inv.getItemInMainHand())) return inv.getItemInMainHand();
        for (int i = 0; i < 36; i++) {
            ItemStack o = inv.getItem(i);
            if (estFleche(o)) return o;
        }
        return null;
    }

    private static boolean estFleche(ItemStack o) {
        return o != null && (o.getType() == Material.ARROW || o.getType() == Material.TIPPED_ARROW || o.getType() == Material.SPECTRAL_ARROW);
    }

    /** Identifiant de la munition si elle a une encoche dessinée, sinon vide (flèche du jeu). */
    private String encoche(ItemStack fleche) {
        if (fleche == null) return "";
        String id = plugin.exemplaires().modele(fleche);
        ModeleObjet m = id == null ? null : plugin.catalogue().modele(id);
        return m != null && m.apparence() != null && m.apparence().encoche() != null ? id : "";
    }
}
