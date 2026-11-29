package pt.setorzero.core;

public class PositionTest {
    public static void main(String[] args) {
        // Testa os níveis problemáticos individualmente
        Level L = Level.ALL[11]; // Nível 12 (Labirinto Subterrâneo)
        System.out.println("Testando nível: " + L.name);
        
        World w = new World(1, 1, L);
        
        // Verifica as posições das bandeiras problemáticas
        String[] problematicSectors = {"Corredor Oeste", "Corredor Este", "Abismo Profundo", "Galeria Leste", "Base Laranja (S-O)"};
        
        for (String sectorName : problematicSectors) {
            for (Sector s : w.sectors) {
                if (s.name.equals(sectorName)) {
                    int tx = (int) (s.fx / World.TILE);
                    int ty = (int) (s.fy / World.TILE);
                    System.out.println("Setor: " + s.name + " - Posição da bandeira: (" + tx + ", " + ty + ")");
                    System.out.println("  Bloqueado: " + w.blockedTile(tx, ty));
                    System.out.println("  Tipo de terreno: " + w.tileAt(tx, ty));
                    break;
                }
            }
        }
    }
}