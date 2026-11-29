package pt.setorzero.core;

public class DebugTest {
    public static void main(String[] args) {
        // Testa os níveis problemáticos individualmente
        Level L = Level.ALL[11]; // Nível 12 (Labirinto Subterrâneo)
        System.out.println("Testando nível: " + L.name);
        
        World w = new World(1, 1, L);
        
        // Imprime informações sobre as unidades
        System.out.println("Unidades:");
        for (Unit u : w.units) {
            System.out.println("  Equipe " + u.team + ": " + u.type.name + " em (" + u.x + ", " + u.y + ")");
        }
        
        // Imprime informações sobre os edifícios
        System.out.println("Edifícios:");
        for (Building b : w.buildings) {
            System.out.println("  " + b.title() + " (Equipe " + b.team + ") em setor " + 
                (b.sector != null ? b.sector.name : "nenhum") + 
                " posição (" + b.tx + ", " + b.ty + ")");
        }
        
        // Imprime informações sobre os setores
        System.out.println("Setores:");
        for (Sector s : w.sectors) {
            System.out.println("  " + s.name + " (Dono: " + s.owner + ") posição (" + s.x0 + ", " + s.y0 + ") a (" + s.x1 + ", " + s.y1 + ")");
        }
    }
}