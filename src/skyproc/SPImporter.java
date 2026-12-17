package skyproc;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.zip.DataFormatException;
import lev.*;
import skyproc.MajorRecord.MajorFlags;
import skyproc.SPGlobal.Language;
import skyproc.SubStringPointer.Files;
import skyproc.assetsHelpers.StringAssetsReader;
import skyproc.assetsHelpers.StringLocationsImporterFactory;
import skyproc.directoryHelpers.PathHelper;
import skyproc.exceptions.BadMod;
import skyproc.exceptions.MissingMaster;
import skyproc.gui.SPProgressBarPlug;

/**
 * Used to import data from files into Mod objects that are ready to be
 * manipulated/exported.
 *
 * @author Justin Swanson
 */
public class SPImporter {

    private static String header = "Importer";
    private static String debugPath = "Mod Import/";
    private String gameInstallationPath;
    private String modManagerProfilePath;
    private Map<String, ArrayList<String>> warnings;
    private ArrayList<File> pluginDirectories = new ArrayList<>();
    private HashMap<String, File> pluginFiles = new HashMap<>();

    /**
     * @deprecated A placeholder constructor not meant to be called.<br> An SPImporter
     * object should only be instantiated as an extended class that overrides
     * the importControl() function.
     */
    public SPImporter() {
    }
    
    
    static SPImporter createDefaultImporter() {
        return new SPImporter();
    }
    
    
    /**
     * Creates a instance of SPImporter with awareness of a mod manager profile's location.
     * This supports mod structures that are outside of the standard game installation.
     * 
     * @param gameInstallationPath Path to Skyrim installation, this should contain the Data folder and Skyrim.exe
     * @param modManagerProfilePath Path to mod manager profile, this should contain plugins.txt
     */
    static public SPImporter createDefaultImporter(String gameInstallationPath, String modManagerProfilePath) {
        return new SPImporter(gameInstallationPath, modManagerProfilePath);
    }
    
    /**
     * Creates a instance of SPImporter with awareness of a mod manager profile's location.
     * This supports mod structures that are outside of the standard game installation.
     * 
     * @param gameInstallationPath Path to Skyrim installation, this should contain the Data folder and Skyrim.exe
     * @param modManagerProfilePath Path to mod manager profile, this should contain plugins.txt
     */
    protected SPImporter(String gameInstallationPath, String modManagerProfilePath) {
        this.gameInstallationPath = gameInstallationPath;
        this.modManagerProfilePath = modManagerProfilePath;
        this.warnings = new HashMap<>();
    }
    
    public Boolean hasWarnings() {
        return this.warnings.isEmpty();
    }

    /**
     * Creates a new thread and runs any code input importControl input the
     * background. This is useful for GUI programs where you don't want the
     * program to freeze while it processes. <br> <br> NOTE: You MUST override
     * importControl() with custom code telling the program what you want it to
     * do input the background.
     */
    static public void runBackgroundImport() {
        (new Thread(new StartImportThread())).start();
    }

    public Boolean containsWarning(String pluginName, String content) {
        String resolvedKey = resolveKey(pluginName);
        return hasWarningUsingResolvedKey(resolvedKey, content);
    }

    private Boolean hasWarningUsingResolvedKey(String resolvedKey, String content) {
        var pluginWarnings = warnings.get(resolvedKey);
        if (pluginWarnings == null) {
            return false;
        }
        for (var warning : pluginWarnings) {
            if (warning.contains(content)) {
                return true;
            }
        }
        return false;
    }

    private String resolveKey(String pluginName) {
        String resolvedKey = pluginName;
        for(var plugin : warnings.keySet()) {
            if (plugin.equalsIgnoreCase(pluginName)) {
                resolvedKey = plugin;
            }
        }
        return resolvedKey;
    }

    private static class StartImportThread implements Runnable {

        @Override
        public void run() {
        }

        public void main(String args[]) {
            (new Thread(new StartImportThread())).start();
        }
    }

    /**
     * Gets the mod manager profile path
     */
    public String getModManagerProfilePath() {
        return this.modManagerProfilePath;
    }

    /**
     * Loads input plugins.txt and reads input the mods the user has active and
     * returns an ArrayList of the ModListings input load order. If a mod being
     * read input fits the criteria of isModToSkip(), then it will be omitted
     * input the results.<br> If any mods on the list are not present input the
     * data folder, they will be skipped.<br><br> If the program cannot locate
     * plugins.txt, it will prompt the user to locate the file themselves. Once
     * they do, it will create a file and use that as a reference for future
     * patch generations.<br><br> Related settings input SPGlobal:<br> -
     * pluginsListPath<br> - pathToData<br> - pluginListBackupPath
     *
     * @Deprecated use getActiveModList(SPImporter)
     * @see SPGlobal
     * @return An ArrayList of ModListings of all active mods present input the
     * data folder.
     * @throws java.io.IOException
     */
    static public ArrayList<ModListing> getActiveModList() throws java.io.IOException {
        return getActiveModList(new SPImporter());
    }

    /**
     * Loads input plugins.txt and reads input the mods the user has active and
     * returns an ArrayList of the ModListings input load order. If a mod being
     * read input fits the criteria of isModToSkip(), then it will be omitted
     * input the results.<br> If any mods on the list are not present input the
     * data folder, they will be skipped.<br><br> If the program cannot locate
     * plugins.txt, it will prompt the user to locate the file themselves. Once
     * they do, it will create a file and use that as a reference for future
     * patch generations.<br><br> Related settings input SPGlobal:<br> -
     * pluginsListPath<br> - pathToData<br> - pluginListBackupPath
     *
     * @see SPGlobal
     * @param importer SkyProc instance with customized configuration
     * @return An ArrayList of ModListings of all active mods present input the
     * data folder.
     * @throws java.io.IOException
     */
    static public ArrayList<ModListing> getActiveModList(SPImporter importer) throws java.io.IOException {
        return getActiveModList(importer.gameInstallationPath, importer);
    }
        
    /**
     * Loads input plugins.txt and reads input the mods the user has active and
     * returns an ArrayList of the ModListings input load order. If a mod being
     * read input fits the criteria of isModToSkip(), then it will be omitted
     * input the results.<br> If any mods on the list are not present input the
     * data folder, they will be skipped.<br><br> If the program cannot locate
     * plugins.txt, it will prompt the user to locate the file themselves. Once
     * they do, it will create a file and use that as a reference for future
     * patch generations.<br><br> Related settings input SPGlobal:<br> -
     * pluginsListPath<br> - pathToData<br> - pluginListBackupPath
     *
     * @see SPGlobal
     * @param gameInstallationPath Location of the game. This folder should include
     * the Data folder and Skyrim.exe file
     * @param importer SkyProc instance with customized configuration
     * @return An ArrayList of ModListings of all active mods present input the
     * data folder.
     * @throws java.io.IOException
     */
    static public ArrayList<ModListing> getActiveModList(String gameInstallationPath, SPImporter importer) throws java.io.IOException {
        if (SPDatabase.activePlugins.isEmpty()) {
            try {
                SPGlobal.sync(true);
                SPDatabase.activePlugins = importer.tryGetActiveModList();
            }
            finally {
                SPGlobal.sync(false);
            }
        }
        return SPDatabase.activePlugins;
    }

    private ArrayList<ModListing> tryGetActiveModList() throws IOException {
        SPGlobal.newSyncLog("Get Active Mod List.txt");
        
        final String logHeader = "IMPORT MODS";
        return new ArrayList(
            getPluginsTxtModList(
                logHeader,
                getCreationClubModList(
                    logHeader,
                    new ArrayList(getImplicitModList(SPGlobal.gameName))
                )
            )
        );
    }

    private List<String> getImplicitModList(String gameName) {
        final boolean isSkyrim = gameName.equals("Skyrim");
        if (isSkyrim) {
            return Collections.unmodifiableList(
                 Arrays.asList(
                    "Skyrim.esm",
                    "Update.esm",
                    "Dawnguard.esm",
                    "HearthFires.esm",
                    "Dragonborn.esm"
                )
            );
        }
        return null;
    }

    private ArrayList<String> getCreationClubModList(String header, ArrayList<String> lines) throws FileNotFoundException, IOException {
        try {
            return tryGetCreationClubModList(openCreationClubPluginFile(), header, lines);
        }catch (java.io.FileNotFoundException e) {
            SPGlobal.logException(e);
            throw e;
        }catch (java.io.IOException e) {
            SPGlobal.logException(e);
            throw e;
        }
    }

    private ArrayList<String> tryGetCreationClubModList(BufferedReader creationClubModFileReader, String header, ArrayList<String> lines) throws IOException {
        String line = creationClubModFileReader.readLine();
        SPGlobal.logSync(header, "Loading in Creation Club Plugins");
        File pluginName;
        while (line != null) {
            line = line.trim();
            SPGlobal.logSync(header, "Checking mod: " + line);
            if (!line.equals("")) {
                pluginName = addMod(line);
                ModListing nextMod = new ModListing(line);
                if (SPGlobal.shouldImport(nextMod) && SPGlobal.shouldImport(line)) {
                    if (pluginName.isFile()) {
                        if (Ln.indexOfIgnoreCase(lines, line) == -1) {
                            SPGlobal.logSync(header, "Adding mod: " + line);
                            lines.add(line);
                        } else if (SPGlobal.logging()) {
                            SPGlobal.logSync(header, "Mod was already added: ", line);
                        }
                    } else if (SPGlobal.logging()) {
                        SPGlobal.logSync(header, "Mod didn't exist: ", line);
                    }
                } else if (SPGlobal.logging()) {
                    SPGlobal.logSync(header, "Mod was on the list to skip: " + line);
                }
            }
            line = creationClubModFileReader.readLine();
        }
        SPDatabase.activePlugins = sortModListings(lines);
        return lines;
    }

    private BufferedReader openCreationClubPluginFile() throws FileNotFoundException {
        return openFileForReading(Paths.get(this.gameInstallationPath, "Skyrim.ccc").toFile());
    }
    
    private BufferedReader openFileForReading(File file) throws FileNotFoundException {
        return new BufferedReader(new FileReader(file));
    }

    private ArrayList<ModListing> getPluginsTxtModList(String header, ArrayList<String> lines) throws FileNotFoundException, IOException {
        try {
            return tryGetModsFromPluginsTxt(openPluginFile(), header, lines);
        }catch (java.io.FileNotFoundException e) {
            SPGlobal.logException(e);
            throw e;
        }catch (java.io.IOException e) {
            SPGlobal.logException(e);
            throw e;
        }
    }

    private ArrayList<ModListing> tryGetModsFromPluginsTxt(BufferedReader modFileReader, String header, ArrayList<String> lines) throws IOException {
        String line = modFileReader.readLine();
        SPGlobal.logSync(header, "Loading in Active Plugins");
        File pluginName;
        while (line != null) {
            if (line.contains("#")) {
                line = line.substring(0, line.indexOf("#"));
            }
            line = line.trim();
            SPGlobal.logSync(header, "Checking mod: " + line);
            if (line.startsWith("*")) {
                line = line.substring(1);
                if (!line.equals("")) {
                    pluginName = addMod(line);
                    ModListing nextMod = new ModListing(line);
                    if (SPGlobal.noModsAfter && nextMod.equals(SPGlobal.getGlobalPatch().getInfo())) {
                        SPGlobal.logSync(header, "Skipping the remaining mods as they were after the patch.");
                        break;
                    } else if (SPGlobal.shouldImport(nextMod) && SPGlobal.shouldImport(line)) {
                        if (pluginName.isFile()) {
                            if (Ln.indexOfIgnoreCase(lines, line) == -1) {
                                SPGlobal.logSync(header, "Adding mod: " + line);
                                lines.add(line);
                            } else if (SPGlobal.logging()) {
                                SPGlobal.logSync(header, "Mod was already added: ", line);
                            }
                        } else if (SPGlobal.logging()) {
                            SPGlobal.logSync(header, "Mod didn't exist: ", line);
                        }
                    } else if (SPGlobal.logging()) {
                        SPGlobal.logSync(header, "Mod was on the list to skip: " + line);
                    }
                }
            }
            line = modFileReader.readLine();
        }
        return sortModListings(lines);
    }

    private BufferedReader openPluginFile() throws IOException, FileNotFoundException {
        return openFileForReading(Paths.get(SPGlobal.getPluginsTxt(modManagerProfilePath)).toFile());
    }
    
    protected File addMod(String pluginName) {
        return getPluginFilePath(pluginName).toFile();
    }
    
    /**
     * Will scan the data folder and ModListings for all .esp and .esm files,
     * regardless of if they are active. It will return a complete list input
     * load order. If a mod being read input fits the criteria of isModToSkip(),
     * then it will be omitted input the results.<br><br> Related settings input
     * SPGlobal:<br> - pathToData
     *
     * @see SPGlobal
     * @return ArrayList of ModListings of all mods present input the data
     * folder.
     */
    static public ArrayList<ModListing> getModList() {
        return getModList(new SPImporter());
    }

    /**
     * Will scan the data folder, mod manager profile (if set), and ModListings for all .esp and .esm files,
     * regardless of if they are active. It will return a complete list input
     * load order. If a mod being read input fits the criteria of isModToSkip(),
     * then it will be omitted input the results.<br><br> Related settings input
     * SPGlobal:<br> - pathToData
     *
     * @see SPGlobal
     * @param importer SkyProc instance with customized configuration
     * @return ArrayList of ModListings of all mods present input the data
     * folder.
     */
    static public ArrayList<ModListing> getModList(SPImporter importer) {
        SPGlobal.newSyncLog("Get All Present Mod List.txt");
        File directory = new File(SPGlobal.pathToDataFixed);
        ArrayList<String> out = new ArrayList<>();
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            for (File f : files) {
                String name = f.getName().toUpperCase();
                if (name.contains(".ESP") || name.contains(".ESM")) {
                    if (!SPGlobal.modsToSkip.contains(new ModListing(f.getName()))) {
                        out.add(f.getName());
                    } else if (SPGlobal.logging()) {
                        SPGlobal.logSync(header, "Mod was on the list to skip: " + name);
                    }
                }
            }
        }
        return importer.sortModListings(out);
    }

    ArrayList<ModListing> sortModListings(List<String> lines) {
        SPGlobal.sync(true);
        //Read it input
        ArrayList<String> esms = new ArrayList<>();
        ArrayList<String> esps = new ArrayList<>();

        for (String line : lines) {
            try {
                RecordFileChannel input = new RecordFileChannel(getPluginFilePath(line).toString());
                ModListing tempListing = new ModListing(line);
                Mod plugin = new Mod(tempListing, extractHeaderInfo(input));
                if (plugin.isFlag(Mod.Mod_Flags.MASTER)) {
                    esms.add(line);
                } else {
                    esps.add(line);
                }
            } catch (Exception e) {
                if (SPGlobal.logging()) {
                    SPGlobal.logSync(header, "Could not read mod file: " + line + ", Sorting based on extension.");
                }
                if (line.toUpperCase().contains(".ESM")) {
                    esms.add(line);
                } else {
                    esps.add(line);
                }
            }

        }

        SPGlobal.flush();

        ArrayList<ModListing> listing = new ArrayList<>();
        for (String m : esms) {
            listing.add(new ModListing(m));
            //false master check
        }
        for (String m : esps) {
            listing.add(new ModListing(m));
        }

        if (SPGlobal.logging()) {
            SPGlobal.logSync(header, "=========  Final sorted load order : ==========");
            int counter = 0;
            for (ModListing m : listing) {
                SPGlobal.logSync(header, Ln.prettyPrintHex(counter++) + " Name: " + m.print());
            }
        }

        SPGlobal.sync(false);
        return listing;
    }

    public Path getPluginFilePath(String pluginName) {        
        for (var directory : getPluginDirectories()) {
            var matchingFile = findFirstMatchingFile(directory, pluginName);
            if (matchingFile != null) {
                return matchingFile.toPath();
            }
        }
        return null;
    }

    private ArrayList<File> getPluginDirectories() { 
        // Why: Cache results if already known.
        // Attempt to speed up SkyProc if run from Mod Organizer in a Linux machine via Wine.
        if (pluginDirectories.isEmpty()) {
            return registerPluginDirectories();
        }
        return pluginDirectories;
    }

    private ArrayList<File> registerPluginDirectories() {
        pluginDirectories.add(getDataPath().toFile());
        pluginDirectories.addAll(includeModManagerDirectoriesIfSpecified(pluginDirectories));
        return pluginDirectories;
    }

    private List<File> includeModManagerDirectoriesIfSpecified(ArrayList<File> pluginDirectories) {
        final String parentDirectoryFilePathKeyword = "..";
        if (this.modManagerProfilePath != null) {
            var modManagerModsDirectory = Paths.get(this.modManagerProfilePath, parentDirectoryFilePathKeyword, parentDirectoryFilePathKeyword, "mods").toFile();
            return Arrays.asList(modManagerModsDirectory.listFiles());
        }
        return Arrays.asList();
    }

    private File findFirstMatchingFile(File directory, String pluginName) {
        // Why: Cache results if already known.
        // Attempt to speed up SkyProc if run from Mod Organizer in a Linux machine via Wine.
        var pluginFile = pluginFiles.get(pluginName);
        if (pluginFile == null) {
            return registerPluginFile(directory, pluginName);
        }
        return pluginFile;
    }

    private File registerPluginFile(File directory, String pluginName) {
        var file = PathHelper.findFirstMatchingFile(directory, pluginName);
        pluginFiles.put(pluginName, file);
        return file;
    }
    
    /**
     * Gets the game Data path. This should contain all of the plugins and archives the game can see at runtime.
     *
     * @return The data folder representation as a Path object
     */
    public Path getDataPath() {
        final String resolvedInstallationPath = this.gameInstallationPath;
        if (resolvedInstallationPath == null) {
            return Path.of("").toAbsolutePath().getParent().getParent();
        }
        return Paths.get(resolvedInstallationPath, "Data");
    }

    /**
     * Imports all mods input the user's Data/ folder, no matter if they are
     * currently active or not. Imports all GRUPs currently supported by
     * SkyProc. If a mod being read input fits the criteria of isModToSkip(),
     * then it will be omitted input the results.<br><br> NOTE: It is suggested
     * for speed reasons to only import the GRUP types you are interested input
     * by using other import functions.
     *
     * @return A set of Mods with all their data imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importAllMods() throws MissingMaster {
        return importAllMods(GRUP_TYPE.values());
    }

    /**
     * Imports all mods input the user's Data/ folder, no matter if they are
     * currently active or not. Imports only GRUPS specified input the
     * parameter. If a mod being read input fits the criteria of isModToSkip(),
     * then it will be omitted input the results.<br><br> Related settings input
     * SPGlobal:<br> - pathToData
     *
     * @see SPGlobal
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importAllMods(GRUP_TYPE... grup_targets) throws MissingMaster {
        return importMods(getModList(), SPGlobal.pathToDataFixed, grup_targets);
    }

    /**
     * Imports all mods input the user's Data/ folder, no matter if they are
     * currently active or not. Imports only GRUPS specified input the
     * parameter. If a mod being read input fits the criteria of isModToSkip(),
     * then it will be omitted input the results.<br><br> Related settings input
     * SPGlobal:<br> - pathToData
     *
     * @see SPGlobal
     * @param grup_targets An arraylist of GRUP_TYPE with the desired types to
     * import
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importAllMods(ArrayList<GRUP_TYPE> grup_targets) throws MissingMaster {
        GRUP_TYPE[] tmp = new GRUP_TYPE[0];
        return importMods(getModList(), SPGlobal.pathToDataFixed, grup_targets.toArray(tmp));
    }

    /**
     * Loads input plugins.txt and reads input the mods the user has active, and
     * loads only those that are also present input the data folder. Imports all
     * GRUPs currently supported by SkyProc. If a mod being read input fits the
     * criteria of isModToSkip(), then it will be omitted input the
     * results.<br><br> If the program cannot locate plugins.txt, it will prompt
     * the user to locate the file themselves. Once they do, it will create a
     * file and use that as a reference for future patch generations.<br><br>
     * NOTE: It is suggested for speed reasons to only import the GRUP types you
     * are interested input by using other import functions.<br><br> Related
     * settings input SPGlobal:<br> - pluginsListPath<br> - pathToData<br> -
     * pluginListBackupPath
     *
     * @see SPGlobal
     * @return A set of Mods with all their data imported and ready to be
     * manipulated.
     * @throws IOException
     * @throws MissingMaster
     */
    static public Set<Mod> importActiveMods() throws IOException, MissingMaster {
        return importActiveMods(GRUP_TYPE.values());
    }

    /**
     * Loads input plugins.txt and reads input the mods the user has active, and
     * loads only those that are also present input the data folder. Imports all
     * GRUPs currently supported by SkyProc. If a mod being read input fits the
     * criteria of isModToSkip(), then it will be omitted input the
     * results.<br><br> If the program cannot locate plugins.txt, it will prompt
     * the user to locate the file themselves. Once they do, it will create a
     * file and use that as a reference for future patch generations.<br><br>
     * NOTE: It is suggested for speed reasons to only import the GRUP types you
     * are interested input by using other import functions.<br><br> Related
     * settings input SPGlobal:<br> - pluginsListPath<br> - pathToData<br> -
     * pluginListBackupPath
     *
     * @see SPGlobal
     * @param importer SkyProc instance with customized configuration
     * @return A set of Mods with all their data imported and ready to be
     * manipulated.
     * @throws IOException
     * @throws MissingMaster
     */
    static public Set<Mod> importActiveMods(SPImporter importer) throws IOException, MissingMaster {
        return importActiveMods(importer, GRUP_TYPE.values());
    }

    /**
     * Loads input plugins.txt and reads input the mods the user has active, and
     * loads only those that are also present input the data folder. Imports
     * only GRUPS specified input the parameter. If a mod being read input fits
     * the criteria of isModToSkip(), then it will be omitted input the
     * results.<br><br> If the program cannot locate plugins.txt, it will prompt
     * the user to locate the file themselves. Once they do, it will create a
     * file and use that as a reference for future patch generations.<br><br>
     * Related settings input SPGlobal:<br> - pluginsListPath<br> -
     * pathToData<br> - pluginListBackupPath
     *
     * @see SPGlobal
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws IOException
     * @throws MissingMaster
     */
    static public Set<Mod> importActiveMods(GRUP_TYPE... grup_targets) throws IOException, MissingMaster {
        return importActiveMods(new SPImporter(), grup_targets);
    }

    /**
     * Loads input plugins.txt and reads input the mods the user has active, and
     * loads only those that are also present input the data folder. Imports
     * only GRUPS specified input the parameter. If a mod being read input fits
     * the criteria of isModToSkip(), then it will be omitted input the
     * results.<br><br> If the program cannot locate plugins.txt, it will prompt
     * the user to locate the file themselves. Once they do, it will create a
     * file and use that as a reference for future patch generations.<br><br>
     * Related settings input SPGlobal:<br> - pluginsListPath<br> -
     * pathToData<br> - pluginListBackupPath
     *
     * @see SPGlobal
     * @param importer SkyProc instance with customized configuration
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws IOException
     * @throws MissingMaster
     */
    static public Set<Mod> importActiveMods(SPImporter importer, GRUP_TYPE... grup_targets) throws IOException, MissingMaster {
        return importer.importMods(grup_targets);
    }
    
    private Set<Mod> importMods(GRUP_TYPE[] grup_targets) throws IOException, MissingMaster {
        return importMods(this, SPImporter.getActiveModList(this), SPGlobal.getDataPath(), grup_targets);
    }

    /**
     * Loads input plugins.txt and reads input the mods the user has active, and
     * loads only those that are also present input the data folder. Imports
     * only GRUPS specified input the parameter. If a mod being read input fits
     * the criteria of isModToSkip(), then it will be omitted input the
     * results.<br><br> If the program cannot locate plugins.txt, it will prompt
     * the user to locate the file themselves. Once they do, it will create a
     * file and use that as a reference for future patch generations.<br><br>
     * Related settings input SPGlobal:<br> - pluginsListPath<br> -
     * pathToData<br> - pluginListBackupPath
     *
     * @see SPGlobal
     * @param grup_targets An arraylist of GRUP_TYPE with the desired types to
     * import
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws IOException
     * @throws MissingMaster
     */
    static public Set<Mod> importActiveMods(ArrayList<GRUP_TYPE> grup_targets) throws IOException, MissingMaster {
        GRUP_TYPE[] tmp = new GRUP_TYPE[0];
        return importMods(new SPImporter().getActiveModList(), SPGlobal.pathToDataFixed, grup_targets.toArray(tmp));
    }

    /**
     * Looks for mods that match the given ModListings inside the data folder.
     * It imports any that are properly located, and loads input only GRUPS
     * specified input the parameter.<br><br> Related settings input
     * SPGlobal:<br> - pathToData<br>
     *
     * @see SPGlobal
     * @param mods ModListings to look for and import from the data folder.
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importMods(ArrayList<ModListing> mods, GRUP_TYPE... grup_targets) throws MissingMaster {
        return importMods(mods, SPGlobal.pathToDataFixed, grup_targets);
    }

    /**
     * Looks for mods that match the given ModListings inside the data folder.
     * It imports any that are properly located, and loads input only GRUPS
     * specified input the parameter.<br><br> Related settings input
     * SPGlobal:<br> - pathToData<br>
     *
     * @see SPGlobal
     * @param mods ModListings to look for and import from the data folder.
     * @param grup_targets An arraylist of GRUP_TYPE with the desired types to
     * import
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importMods(ArrayList<ModListing> mods, ArrayList<GRUP_TYPE> grup_targets) throws MissingMaster {
        GRUP_TYPE[] tmp = new GRUP_TYPE[0];
        return importMods(mods, SPGlobal.pathToDataFixed, grup_targets.toArray(tmp));
    }

    /**
     * Looks for mods that match the given ModListings inside the data folder.
     * It imports any that are properly located, and loads ALL GRUPs supported
     * by SkyProc.<br><br> NOTE: It is suggested for speed reasons to only
     * import the GRUP types you are interested input by using other import
     * functions.<br><br> Related settings input SPGlobal:<br> - pathToData
     *
     * @see SPGlobal
     * @param mods ModListings to look for and import from the data folder.
     * @return A set of Mods with all GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importMods(ArrayList<ModListing> mods) throws MissingMaster {
        return importMods(mods, SPGlobal.pathToDataFixed, GRUP_TYPE.values());
    }

    /**
     * Looks for mods that match the given ModListings input the path specified.
     * It imports any that are properly located, and loads ALL GRUPs supported
     * by SkyProc.<br><br> NOTE: It is suggested for speed reasons to only
     * import the GRUP types you are interested input by using other import
     * functions.
     *
     * @param mods ModListings to look for and import from the data folder.
     * @param path Path from patch location to where to load mods from.
     * @return A set of Mods with all GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importMods(ArrayList<ModListing> mods, String path) throws MissingMaster {
        return importMods(mods, path, GRUP_TYPE.values());
    }

    /**
     * Looks for mods that match the given ModListings input the path specified.
     * It imports any that are properly located, and loads input only GRUPS
     * specified input the parameter.
     *
     * @param mods ModListings to look for and import from the data folder.
     * @param path Path from patch location to where to load mods from.
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importMods(final ArrayList<ModListing> mods, String path, GRUP_TYPE... grup_targets) throws MissingMaster {
        return importMods(new SPImporter(), mods, path, grup_targets);
    }

    /**
     * Looks for mods that match the given ModListings input the path specified.
     * It imports any that are properly located, and loads input only GRUPS
     * specified input the parameter.
     *
     * @param importer SkyProc instance with customized configuration
     * @param mods ModListings to look for and import from the data folder.
     * @param path Path from patch location to where to load mods from.
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A set of Mods with specified GRUPs imported and ready to be
     * manipulated.
     * @throws MissingMaster
     */
    static public Set<Mod> importMods(SPImporter importer, final ArrayList<ModListing> mods, String path, GRUP_TYPE... grup_targets) throws MissingMaster {

        if (grup_targets.length == 0) {
            SPGlobal.logMain(header, "Skipping import because requests were empty.");
            return new HashSet<>(0);
        }

        if (SPGlobal.logging()) {
            SPGlobal.logMain(header, "Starting import of targets: ");
            String grups = "";
            for (GRUP_TYPE g : grup_targets) {
                grups += "   " + g.toString() + " ";
            }
            SPGlobal.logMain(header, grups);
            SPGlobal.logMain(header, "In mods: ");
            for (ModListing m : mods) {
                SPGlobal.logMain(header, "   " + m.print());
            }

        }
        String header = "Import Mods";

        Set<Mod> outSet = new TreeSet<>();

        SPProgressBarPlug.setMax(mods.size(), "Importing plugins.");

        for (int i = 0; i < mods.size(); i++) {
            String mod = mods.get(i).print();
            SPProgressBarPlug.setStatusNumbered(genStatus(mods.get(i)));
            if (!SPGlobal.modsToSkip.contains(new ModListing(mod))) {
                try {
                    outSet.add(importer.importMod(new ModListing(mod), i, path, true, grup_targets));
                } catch (MissingMaster m) {
                    throw m;
                } catch (BadMod ex) {
                    SPGlobal.logError(header, "Exception occured while importing mod : " + mod);
                    SPGlobal.logError(header, "  Message: " + ex);
                    SPGlobal.logError(header, "  Stack: ");
                    for (StackTraceElement s : ex.getStackTrace()) {
                        SPGlobal.logError(header, "  " + s.toString());
                    }
                    SPGlobal.logError(header, "Skipping a bad mod: " + mod);
                    SPGlobal.logError(header, "  " + ex.toString());
                }
            } else {
                SPProgressBarPlug.setStatusNumbered(genStatus(mods.get(i)) + ": Skipped!");
            }
            SPProgressBarPlug.incrementBar();
        }

        if (SPGlobal.logging()) {
            SPGlobal.logMain(header, "Done Importing Mods.");
        }
        System.gc();
        return outSet;
    }

    /**
     * Looks for a mod matching the ModListing inside the given path. If
     * properly located, it imports only GRUPS specified input the parameter.
     *
     * @param listing Mod name and suffix to look for.
     * @param path Path to look for the mod data.
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A mod with the specified GRUPs imported and ready to be
     * manipulated.
     * @throws BadMod If SkyProc runs into any unexpected data structures, or
     * has any error importing a mod at all.
     * @throws MissingMaster
     */
    static public Mod importMod(ModListing listing, String path, GRUP_TYPE... grup_targets) throws BadMod, MissingMaster {
        return importMod(SPImporter.createDefaultImporter(), listing, path, grup_targets);
    }
    
    /**
     * Looks for a mod matching the ModListing inside the given path. If
     * properly located, it imports only GRUPS specified input the parameter.
     *
     * @param importer SkyProc instance with customized configuration
     * @param listing Mod name and suffix to look for.
     * @param path Path to look for the mod data.
     * @param grup_targets Any amount of GRUP targets, separated by commas, that
     * you wish to import.
     * @return A mod with the specified GRUPs imported and ready to be
     * manipulated.
     * @throws BadMod If SkyProc runs into any unexpected data structures, or
     * has any error importing a mod at all.
     * @throws MissingMaster
     */
    static public Mod importMod(SPImporter importer, ModListing listing, String path, GRUP_TYPE... grup_targets) throws BadMod, MissingMaster {
        return importer.importMod(listing, 1000, path, true, grup_targets);
    }

    /**
     * Looks for a mod matching the ModListing inside the given path. If
     * properly located, it imports only GRUPS specified input the parameter.
     *
     * @param listing Mod name and suffix to look for.
     * @param index Position of the mod in the load order
     * @param path Path to look for the mod data.
     * @param grup_targets An ArrayList of GRUP targets that you wish to import.
     * @param addtoDb Save the mod for future reference
     * @return A mod with the specified GRUPs imported and ready to be
     * manipulated.
     * @throws BadMod If SkyProc runs into any unexpected data structures, or
     * has any error importing a mod at all.
     *
     * public Mod importMod(ModListing listing, String path,
     * ArrayList<GRUP_TYPE> grup_targets) throws BadMod { GRUP_static Type[]
     * types = new GRUP_TYPE[grup_targets.size()]; types =
     * grup_targets.toArray(types); return importMod(listing, path, types);
     */
    public Mod importMod(ModListing listing, int index, String path, Boolean addtoDb, GRUP_TYPE... grup_targets) throws BadMod, MissingMaster {
        if (!Consistency.isImported()) {
            Consistency.importConsistency(true);
        }
        SPGlobal.sync(true);
        try {
            return tryImportMod(listing, grup_targets, addtoDb);
        } catch (MissingMaster m) {
            throw m;
        } catch (NullPointerException n) {
            var exception = new BadMod(String.format("Mod not found while attempting to import: %s", listing.print()));
            exception.initCause(n);
            throw exception;
        } catch (Exception e) {

            SPGlobal.logError(header, "Exception occured while importing mod : " + path);
            SPGlobal.logError(header, "  Message: " + e);
            SPGlobal.logError(header, "  Stack: ");
            for (StackTraceElement s : e.getStackTrace()) {
                SPGlobal.logError(header, "  " + s.toString());
            }

            SPGlobal.logException(e);
            throw new BadMod("Ran into an exception, check SPGlobal.logs for more details.");
        } finally {
            SPGlobal.sync(false);
        }
    }
    
    private Mod tryImportMod(ModListing listing, GRUP_TYPE[] grup_targets, Boolean addtoDb) throws Exception, MissingMaster {
        var pluginName = listing.print();
        
        RecordFileChannel input = new RecordFileChannel(getPluginFilePath(pluginName).toString());
        Mod plugin = new Mod(listing, extractHeaderInfo(input));
        if (SPGlobal.logMods) {
            SPGlobal.logMod(plugin, header, "Opened filestream to mod: " + pluginName);
        }
        if (SPGlobal.checkMissingMasters) {
            checkMissingMasters(plugin);
        }
        plugin.input = input;
        if (SPGlobal.streamMode) {
            plugin.input = input;
        }
        
        if (plugin.isFlag(Mod.Mod_Flags.STRING_TABLED)) {
            importStringLocations(plugin);
            plugin.openStringStreams(this);
        }
        
        GRUPIterator iter = new GRUPIterator(grup_targets, input);
        while (iter.hasNext()) {
            String result = iter.loading();
            SPProgressBarPlug.setStatusNumbered(genStatus(listing) + ": " + result);
            if (SPGlobal.logMods) {
                SPGlobal.logMod(plugin, header, "================== Loading in GRUP " + result + ": ", plugin.getName(), " ===================");
            }
            plugin.parseData(result, iter.next());
            SPGlobal.flush();
        }
        
        if (addtoDb) {
            SPDatabase.add(plugin);
        }
        
        if (!SPGlobal.streamMode) {
            input.close();
        }
        SPProgressBarPlug.setStatusNumbered(genStatus(listing) + ": Done");
        
        return plugin;
    }

    /**
     * Looks for a mod matching the ModListing inside the given path. If
     * properly located, it imports only GRUPS specified input the parameter.
     *
     * @param listing Mod name and suffix to look for.
     * @param grup_targets An ArrayList of GRUP targets that you wish to import.
     * @return A mod with the specified GRUPs imported and ready to be
     * manipulated.
     * @throws BadMod If SkyProc runs into any unexpected data structures, or
     * has any error importing a mod at all.
     *
     * public Mod importMod(ModListing listing, String path,
     * ArrayList<GRUP_TYPE> grup_targets) throws BadMod { GRUP_static Type[]
     * types = new GRUP_TYPE[grup_targets.size()]; types =
     * grup_targets.toArray(types); return importMod(listing, path, types);
     * @throws MissingMaster
     */
    public static Mod importMod(ModListing listing, GRUP_TYPE... grup_targets) throws BadMod, MissingMaster {
        return importMod(listing, SPGlobal.pathToDataFixed, grup_targets);
    }

    void checkMissingMasters(Mod plugin) throws MissingMaster {
        ArrayList<ModListing> missingMasters = new ArrayList<>();
        for (ModListing master : plugin.getMasters()) {
            try {
                RecordFileChannel input = new RecordFileChannel(getPluginFilePath(master.print()).toString());
                ModListing tempListing = new ModListing(master.print());
                Mod masterMod = new Mod(tempListing, extractHeaderInfo(input));
                if (SPDatabase.getMod(tempListing) == null && SPGlobal.shouldImport(master)) {
                    missingMasters.add(master);
                }
            } catch (Exception exception) {
                missingMasters.add(master);
            }
        }
        if (!missingMasters.isEmpty()) {
            String error = "\n" + plugin.toString() + " has some missing masters:";
            for (ModListing m : missingMasters) {
                error += "\n  - " + m.toString();
            }
            throw new MissingMaster(error);
        }
    }

    /**
     * A rudimentary mod data Iterator that returns data of subrecords matching
     * typestring. Will parse all active mods. NOTE: Not for general use and not
     * heavily tested. Use at your own risk.
     *
     * @param typeString
     * @param grups
     * @return
     */
    static public DirtyParsingIterator getSubRecordsInGRUPs(String typeString, String... grups) {
        return new DirtyParsingIterator(typeString, grups);
    }

    /**
     *
     * A rudimentary mod data Iterator that returns data of subrecords matching
     * typestring. NOTE: Not for general use and not heavily tested. Use at your
     * own risk.
     *
     * @param targetMod
     * @param typeString
     * @param grups
     * @return
     */
    static public DirtyParsingIterator getSubRecordsInGRUPs(ModListing targetMod, String typeString, String... grups) {
        return new DirtyParsingIterator(targetMod, typeString, grups);
    }

    static class GRUPIterator implements Iterator<RecordShrinkArray> {

        LInChannel input;
        ArrayList<String> targets;
        String loading;

        GRUPIterator() {
            targets = new ArrayList<>(0);
        }

        GRUPIterator(GRUP_TYPE[] grup_targets, LInChannel input) {
            ArrayList<GRUP_TYPE> tmp = new ArrayList<>(Arrays.asList(grup_targets));
            for (GRUP_TYPE g : new ArrayList<>(tmp)) {
                if (GRUP_TYPE.unfinished(g) && !GRUP_TYPE.internal(g)) {
                    tmp.remove(g);
                }
            }
            targets = new ArrayList<>(tmp.size());
            for (GRUP_TYPE g : tmp) {
                targets.add(g.toString());
            }
            this.input = input;
        }

        @Override
        public boolean hasNext() {
            if (targets.isEmpty()) {
                return false;
            }
            try {
                loading = scanToGRUPStart(input, targets);
                targets.remove(loading);
                return !"NULL".equals(loading);
            } catch (IOException ex) {
                SPGlobal.logException(ex);
                return false;
            }
        }

        @Override
        public RecordShrinkArray next() {
            RecordShrinkArray out;
            try {
                out = extractGRUPData(input);
            } catch (IOException ex) {
                SPGlobal.logException(ex);
                out = new RecordShrinkArray();
            }
            return out;
        }

        public String loading() {
            return loading;
        }

        @Override
        public void remove() {
        }
    }

    /**
     * A rudimentary parser/iterator that returns data of subrecords with the
     * desired typestring.
     */
    public static class DirtyParsingIterator implements Iterator<RecordShrinkArray> {

        String typeString;
        ArrayList<String> grups;
        LImport input;
        LInChannel fileInput;
        LShrinkArray uncompressed = new LShrinkArray(new byte[0]);
        String inputStr = "";
        String majorRecordType = "";
        RecordShrinkArray next;
        ArrayList<ModListing> activeMods;
        ModListing activeMod;

        DirtyParsingIterator(String typeString, String[] grups) {
            init(typeString, grups);
            try {
                activeMods = new SPImporter().getActiveModList();
            } catch (IOException ex) {
                activeMods = new ArrayList<>();
                SPGlobal.logException(ex);
            }
            switchToNextMod();
        }

        DirtyParsingIterator(ModListing mod, String typeString, String[] grups) {
            init(typeString, grups);
            activeMods = new ArrayList<>();
            activeMods.add(mod);
            switchToNextMod();
        }

        void init(String typeString, String[] grupTypes) {
            this.typeString = typeString;
            grups = new ArrayList<>(Arrays.asList(grupTypes));
        }

        /**
         *
         * @return Current mod being imported from.
         */
        public ModListing activeMod() {
            return activeMod;
        }

        /**
         *
         * @return
         */
        @Override
        public boolean hasNext() {
            grabNext();
            return next != null;
        }

        /**
         *
         * @return
         */
        @Override
        public RecordShrinkArray next() {
            return next;
        }

        void grabNext() {

            while (fileInput.available() >= 4 || uncompressed.available() >= 4) {
                if (uncompressed.available() >= 4) {
                    input = uncompressed;
                } else {
                    input = fileInput;
                }
                inputStr = input.extractString(0, 4);
                if ("TES4".equals(inputStr)) {
                    input.skip(input.extractInt(4) + 16);
                } else if ("GRUP".equals(inputStr)) {
                    int size = input.extractInt(4);
                    String tmpMajorType = input.extractString(0, 4);
                    if (grups.contains(tmpMajorType)) {
                        input.skip(12);
                        majorRecordType = tmpMajorType;
                    } else if (!tmpMajorType.matches("[a-zA-Z0-9_]*")) {
                        input.skip(12);
                    } else {
                        input.skip(size - 12);
                    }
//		    System.out.println("Passed GRUP");
                } else if (majorRecordType.equals(inputStr)
                        || "REFR".equals(inputStr)
                        || "ACHR".equals(inputStr)
                        || "LAND".equals(inputStr)
                        || "NAVM".equals(inputStr)
                        || "NVNM".equals(inputStr)) {
                    // If major record is target type
                    if (typeString.equals(inputStr)) {
                        next = new RecordShrinkArray(input.extract(input.extractInt(4) + 16));
                        return;
                    }

                    // Uncompress if compressed
                    int size = input.extractInt(4);
                    LFlags flags = new LFlags(input.extract(4));
                    input.extract(4); //FormID
                    input.skip(8);

                    if (inputStr.equals("NAVM")) {
                        input.skip(size);
//			System.out.println("Skipping size:  " + size);
                        continue;
                    }

                    if (flags.get(MajorFlags.Compressed.value)) {
                        uncompressed = new LShrinkArray(input.extract(size));
                        try {
                            uncompressed = uncompressed.correctForCompression();
                        } catch (DataFormatException ex) {
                            SPGlobal.logException(ex);
                        }
                    }

                } else if (typeString.equals(inputStr)) {
                    // Found target type
                    next = new RecordShrinkArray(input.extract(input.extractInt(2)));
                    return;
                } else {
                    // Skip Subrecord
//		    System.out.println(inputStr + " sub record");
                    input.skip(input.extractInt(2));
                }
            }

            if (switchToNextMod()) {
                grabNext();
            }
        }

        boolean switchToNextMod() {
            if (fileInput != null) {
                fileInput.close();
            }
            // If we have mods left, switch to it.
            if (activeMods.size() > 0) {
                fileInput = new LInChannel(SPGlobal.pathToDataFixed + activeMods.get(0).print());
                activeMod = activeMods.get(0);
                activeMods.remove(0);
                return true;
            } else {
                next = null;
            }
            return false;
        }

        /**
         *
         */
        @Override
        public void remove() {
        }
    }

    static ByteBuffer extractHeaderInfo(LInChannel in) {
        if (Ln.arrayToString(in.extractInts(0, 4)).equals("TES4")) {
            int size = Ln.arrayToInt(in.extractInts(0, 4)) + 24;  // +24 for TES4 extra info
            in.skip(-8); // To start of TES4 header
            return in.extractByteBuffer(0, size);
        }
        return ByteBuffer.allocate(0);
    }

    void importStringLocations(Mod mod) {
        String logHeader = "Importing Strings";
        if (SPGlobal.logMods) {
            SPGlobal.logMod(mod, logHeader, "Importing Strings");
        }
        for (Files f : SubStringPointer.Files.values()) {
            try {
                importStringLocations(mod, f);
            } catch (IOException | DataFormatException e) {
                SPGlobal.logError(logHeader, "Error Importing Strings " + f + ": " + e);
            }
        }
    }

    void importStringLocations(Mod plugin, SubStringPointer.Files file) throws FileNotFoundException, IOException, DataFormatException {
        for (Language l : getPossibleLanguages()) {
            StringAssetsReader reader = getStringLocationsImporter(plugin, l, file);
            if (reader != null) {
                plugin.importStringLocations(file, reader, l);
                logSuccessfulStringLocationsImportIfLoggingEnabled(plugin, file, l);
                return;
            }
        }
        warnMissingStringsFiles(plugin);

    }
    private StringAssetsReader getStringLocationsImporter(Mod plugin, Language l, Files file) throws DataFormatException, IOException {
        String strings = getStringFilePath(plugin, l, file);
        var pluginPath = this.getPluginFilePath(plugin.getName()).getParent();
        var stringLocationsImporter = StringLocationsImporterFactory.createImporter(pluginPath, file, strings);
        return stringLocationsImporter.createAssetsReader(plugin, this);
    }

    static String getStringFilePath(Mod plugin, Language l, SubStringPointer.Files file) {
        return "Strings\\" + plugin.getName().substring(0, plugin.getName().indexOf(".es")) + "_" + l + "." + file;
    }


    private void logSuccessfulStringLocationsImportIfLoggingEnabled(Mod plugin, Files file, Language l) {
        if (SPGlobal.logMods) {
            SPGlobal.logMod(plugin, header, "Loaded " + file + " from language: " + l);
        }
    }

    private ArrayList<Language> getPossibleLanguages() {
        ArrayList<Language> languageList = new ArrayList<>();
        languageList.add(SPGlobal.language);
        languageList.addAll(Arrays.asList(Language.values()));
        return languageList;
    }

    private void warnMissingStringsFiles(Mod plugin) {
        final String pluginName = plugin.toString();
        final String message = pluginName + " did not have Strings files (loose or in BSA).";
        this.warnings = setWarning(this.warnings, pluginName, message);
        SPGlobal.logError(header, message);
    }

    private Map<String, ArrayList<String>> setWarning(Map<String, ArrayList<String>> allWarnings, final String pluginName, final String message) {
        var pluginWarnings = allWarnings.get(pluginName);
        if (pluginWarnings == null) {
            allWarnings.put(pluginName, new ArrayList(Arrays.asList(message)));
        } else {
            pluginWarnings.add(message);
        }
        return allWarnings;
    }

    static String scanToGRUPStart(LInChannel in, ArrayList<String> target) throws java.io.IOException {
        String type;
        String intro;
        int size;

        while (in.available() >= 12) {
            intro = Ln.arrayToString(in.getBytes(0, 4));
            if ("TES4".equals(intro)) {
                extractHeaderInfo(in);
            }
            size = Ln.arrayToInt(in.extractInts(4, 4));
            type = Ln.arrayToString(in.extractInts(0, 4));
            for (String t : target) {
                if (t.equals(type)) {
                    in.skip(-12); // Go to start of GRUP
                    return type;
                }
            }
            // else skip GRUP
            in.skip(size - 12);  // -12 for parts already read input
        }

        return "NULL";
    }

    static RecordShrinkArray extractGRUPData(LInChannel in) throws IOException {
        return new RecordShrinkArray(in, getGRUPsize(in));
    }

    static int getGRUPsize(LInChannel in) {
        int size = Ln.arrayToInt(in.extractInts(4, 4));
        in.skip(-8); // Back to start of GRUP
        return size;
    }

    static private String genStatus(ModListing mod) {
        return "Importing " + mod.print();
    }
}
