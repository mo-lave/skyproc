/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.gui;

import java.awt.Font;

/**
 *
 * @author mo-lave
 */
public class FontHelper {
    public static Font getFontWithNormalizedSize(Font font, float size) {
        // Why: Fonts from dependencies may return fallback fonts that have different sizes. If fallbacks are returned, we want them to have the size we want.
        // Reference: https://web.archive.org/web/20190313050219/https://stackoverflow.com/questions/10630738/how-to-set-strings-font-size-style-in-java-using-the-font-class/10630763#10630763
        return font.deriveFont(size);
    }
}
