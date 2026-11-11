package dinosaurwizard.elytrafly;

import dinosaurwizard.elytrafly.modules.ElytraFlyPro.ElytraFlyPro;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class UniversalElytraFlyAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOG.info("Initializing Universal Elytra Fly");

        // Modules
        Modules.get().add(new ElytraFlyPro());
    }

    @Override
    public void onRegisterCategories() {
        // None
    }

    @Override
    public String getPackage() {
        return "dinosaurwizard.elytrafly";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("Gingerbeard5773", "universal-elytra-fly");
    }
}
