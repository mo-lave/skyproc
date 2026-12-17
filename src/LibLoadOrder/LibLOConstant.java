/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LibLoadOrder;

/**
 * Library constants.
 * Game launchers that combine Skyrim Special and Anniversary Editions (ex. Steam) should use LIBLO_GAME_TES5SE for both
 * Skyrim AE installations in launchers that separate Anniversary and Special Editions (ex. Heroic) should use LIBLO_GAME_TES5AE
 * 
 * @author mo-lave
 */
public enum LibLOConstant {
    LIBLO_GAME_TES3(1),
    LIBLO_GAME_TES4(2),
    LIBLO_GAME_TES5(3),
    LIBLO_GAME_FO3(4),
    LIBLO_GAME_FNV(5),
    LIBLO_GAME_FO4(6),
    LIBLO_GAME_TES5SE(7),
    LIBLO_GAME_TES5AE(11),
    LIBLO_GAME_TES6(12),

    LIBLO_METHOD_TIMESTAMP(8),
    LIBLO_METHOD_TEXTFILE(9),
    LIBLO_METHOD_ASTERISK(10);
    
    // Reference: http://web.archive.org/web/20240904005552/https://stackoverflow.com/questions/8811815/is-it-possible-to-assign-numeric-value-to-an-enum-in-java
    
    private final int constantVal;
    
    LibLOConstant(int constantVal) {
        this.constantVal = constantVal;
    }
    
    public int getNumVal() {
        return constantVal;
    }
}