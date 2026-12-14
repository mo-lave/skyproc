/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.assetsHelpers;

import java.io.File;
import java.nio.file.Path;
import skyproc.SubStringPointer;
import skyproc.directoryHelpers.PathHelper;

/**
 *
 * @author mo-lave
 */
public class StringLocationsImporterFactory {
    static public IStringLocationsImporter createImporter(Path pluginPath, SubStringPointer.Files file, String stringsFilePath) {
        final String windowsPathSeparator = "\\\\";
        var stringsFilePathParts = stringsFilePath.split(windowsPathSeparator);
        var folder = stringsFilePathParts[0];
        var stringsFileName =  stringsFilePathParts[1];
        File stringsFile = PathHelper.findFirstMatchingFile(pluginPath.resolve(folder).toFile(), stringsFileName);
        if ((stringsFile != null) && stringsFile.isFile()) {
            return new LooseFilesStringLocationsImporter(file, stringsFile.toPath());
        }
        return new ArchiveStringLocationsImporter(file, stringsFilePath);
    }
}
