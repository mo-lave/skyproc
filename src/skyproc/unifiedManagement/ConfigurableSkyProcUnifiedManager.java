/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.unifiedManagement;

import java.awt.Color;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import javax.swing.JFrame;
import lev.gui.LSaveFile;
import skyproc.GRUP_TYPE;
import skyproc.Mod;
import skyproc.ModListing;
import skyproc.SPGlobal;
import skyproc.SPImporter;
import skyproc.gui.SPMainMenuPanel;
import skyproc.gui.SUM;
import skyproc.gui.SUMprogram;

/**
 * SUM - SkyProc Unified Manager<br> This is the main program that hooks
 * together various SkyProc patchers and streamlines their patching processing.
 * 
 * Use this class to support mod managers.
 *
 * @author mo-lave
 */
public class ConfigurableSkyProcUnifiedManager implements IConfigurableSkyprocUnifiedManager {

    // Skyrim AE-compatible patchers
    private SUMprogram aeCompatibleProgram = null;
    
    // LE and SE-era patcher compatibility
    private SUM unifiedManager = null;
    private SPImporter defaultImporter = null;
    
    /**
     * Creates a configurable SkyProcUnifiedManager
     * 
     * @param modManagerProfilePath If specified, the program will look for plugins in a mod manager.
     */
    public ConfigurableSkyProcUnifiedManager(String modManagerProfilePath) {
        var program = new SUMprogram(modManagerProfilePath);
        this.aeCompatibleProgram = program;
    }
    
    /**
     * Wraps a legacy SUM instance inside a ConfigurableSkyprocUnifiedManager. Mod discovery
     * and handling will include active Creation Club content, with the addition of
     * the ability to discover game installations in Linux with Proton compatibility.
     * 
     * @param hook The legacy SUM program
     */
    public ConfigurableSkyProcUnifiedManager(SUM hook) {
        this.unifiedManager = hook;
        this.defaultImporter = SPImporter.createDefaultImporter(Path.of(SPGlobal.getDataPath(), "..").toString(), null);
    }

    /**
     *
     * @return The configurable SkyProc importer instance. Program arguments are stored here.
     */
    @Override
    public SPImporter getSPImporter() {
        if (aeCompatibleProgram != null) {
            return aeCompatibleProgram.getSPImporter();
        }
        return defaultImporter;
    }

    @Override
    public String getName() {
        return unifiedManager.getName();
    }

    @Override
    public GRUP_TYPE[] dangerousRecordReport() {
        return unifiedManager.dangerousRecordReport();
    }

    @Override
    public GRUP_TYPE[] importRequests() {
        return unifiedManager.importRequests();
    }

    @Override
    public boolean importAtStart() {
        return unifiedManager.importAtStart();
    }

    @Override
    public boolean hasStandardMenu() {
        return unifiedManager.hasStandardMenu();
    }

    @Override
    public SPMainMenuPanel getStandardMenu() {
        return unifiedManager.getStandardMenu();
    }

    @Override
    public boolean hasCustomMenu() {
        return unifiedManager.hasCustomMenu();
    }

    @Override
    public JFrame openCustomMenu() {
        return unifiedManager.openCustomMenu();
    }

    @Override
    public boolean hasLogo() {
        return unifiedManager.hasLogo();
    }

    @Override
    public URL getLogo() {
        return unifiedManager.getLogo();
    }

    @Override
    public boolean hasSave() {
        return unifiedManager.hasSave();
    }

    @Override
    public LSaveFile getSave() {
        return unifiedManager.getSave();
    }

    @Override
    public String getVersion() {
        return unifiedManager.getVersion();
    }

    @Override
    public ModListing getListing() {
        return unifiedManager.getListing();
    }

    @Override
    public Mod getExportPatch() {
        return unifiedManager.getExportPatch();
    }

    @Override
    public Color getHeaderColor() {
        return unifiedManager.getHeaderColor();
    }

    @Override
    public boolean needsPatching() {
        return unifiedManager.needsPatching();
    }

    @Override
    public String description() {
        return unifiedManager.description();
    }

    @Override
    public ArrayList<ModListing> requiredMods() {
        return unifiedManager.requiredMods();
    }

    @Override
    public void onStart() throws Exception {
        unifiedManager.onStart();;
    }

    @Override
    public void onExit(boolean patchWasGenerated) throws Exception {
        unifiedManager.onExit(patchWasGenerated);
    }

    @Override
    public void runChangesToPatch() throws Exception {
        unifiedManager.runChangesToPatch();;
    }
}
