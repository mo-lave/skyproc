package LibLoadOrder;

import java.util.List;

//https://github.com/WrinklyNinja/libloadorder/blob/e73f98b8acc255d2318e28ab72684dfcb74e6015/src/backend/LoadOrder.cpp
public class LoadOrder {
    public static final int maxActivePlugins = 255;
    private static final int defaultIntReturnVal = -1;
    private PathCache pathCache;
    private List<Plugin> loadOrder;
    private GameSettings gameSettings;

    public LoadOrder(GameSettings gameSettings) {
        this.gameSettings = gameSettings;
    }

    public void load() {
        for (int i = 0; i < loadOrder.size();) {
            Plugin lo = loadOrder.get(i);
            if (lo.hasFileChanged(gameSettings.getPluginsFolder())) {
                loadOrder.set(i, new Plugin(lo.getName(), gameSettings));
            }
            ++i;
        }
    }

    public void save() {

    }

    public List<String> getLoadOrder() {
        return null;
    }

    public int getPosition(String pluginName) {
        return defaultIntReturnVal;
    }

    public String getPluginAtPosition(int index) {
        return null;
    }

    public void setLoadOrder(List<String> pluginNames) {

    }

    public void setPosition(String pluginName, int loadOrderIndex) {

    }

    public List<String> getActivePlugins() {
        return null;
    }

    public Boolean isActive(String pluginName) {
        return false;
    }

    public void setActivePlugins(List<String> pluginNames) {

    }

    public void activate(String pluginName) {

    }

    public void deactivate(String pluginName) {

    }

    public static Boolean isSynchronised(GameSettings gameSettings) {
        return false;
    }

    public void clear() {

    }

    private void loadFromFile(String file) {

    }

    private void loadActivePlugins() {

    }

    private void addMissingPlugins() {

    }

    private void addImplicitlyActivePlugins() {

    }

    private void deactivateExcessPlugins() {

    }

    private void saveTimestampLoadOrder() {

    }

    private void saveTextfileLoadOrder() {

    }

    private void saveActivePlugins() {

    }

    private int getMasterPartitionPoint() {
        return defaultIntReturnVal;
    }

    private int countActivePlugins() {
        return defaultIntReturnVal;
    }

    private Plugin getPluginObject(String pluginName) {
        return null;
    }

    private int getAppendPosition(String plugin) {
        return defaultIntReturnVal;
    }

    private Boolean contains(String pluginName) {
        return false;
    }


    private int addToLoadOrder(String pluginName) {
        return defaultIntReturnVal;
    }
}
