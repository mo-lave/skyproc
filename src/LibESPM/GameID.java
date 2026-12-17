/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LibESPM;

/**
 *
 * @author mo-lave
 */
public enum GameID {
    GAME_ID_OBLIVION(0),
    GAME_ID_MORROWIND(2),
    GAME_ID_SKYRIM(1),
    GAME_ID_SENTINEL,
    GAME_ID_FALLOUT3(GameID.GAME_ID_SKYRIM.getNumVal()),
    GAME_ID_FALLOUTNV(GameID.GAME_ID_SKYRIM.getNumVal()),
    GAME_ID_FALLOUT4(GameID.GAME_ID_SKYRIM.getNumVal());
    
    // Reference: http://web.archive.org/web/20240904005552/https://stackoverflow.com/questions/8811815/is-it-possible-to-assign-numeric-value-to-an-enum-in-java
    
    private int constantVal;
    private static int nextValue;
    
    GameID() {
        setValueAutomatic();
    }

    private void setValueAutomatic() {
        constantVal = GameID.nextValue;
        GameID.nextValue++;
    }
    
    GameID(int constantVal) {
        this.constantVal = constantVal;
    }

    private void setValueSpecific(int constantVal) {
        this.constantVal = constantVal;
        if (constantVal >= GameID.nextValue) {
            GameID.nextValue = constantVal + 1;
        }
    }
    
    public int getNumVal() {
        return constantVal;
    }
}