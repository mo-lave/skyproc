/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.directoryHelpers;

import java.io.File;
import java.nio.file.Path;

/**
 *
 * @author mo-lave
 */
public class PathHelper {
    static public Path getPathOf(String firstPathElement, String... otherPathElemetns) {
        // Why: It is recommended to obtain a Path via the Path.of methods instead of via
        // the get methods defined in this class as this class may be deprecated in a
        // future release.
        // Reference: http://web.archive.org/web/20261213180648/https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/nio/file/Paths.html
        return Path.of(firstPathElement, otherPathElemetns);
    }
    
    static public File findFirstMatchingFile(File directory, String fileName) {
        var matchingPlugins = directory.listFiles((d, n) -> n.equalsIgnoreCase(fileName));
        if ((matchingPlugins != null) && (matchingPlugins.length > 0)) {
            return matchingPlugins[0];
        }
        return null;
    }
}
