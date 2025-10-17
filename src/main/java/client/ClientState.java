package client;

public class ClientState {
    public String room = "-";
    public String status = "-";          // WAITING / IN_PROGRESS / FINISHED / ERROR
    public char[][] board = new char[6][7];
    public char turn = '-';              // 'R'/'Y' או '-'
    public String me = "-";              // "1"/"2"/"-"
    public String winner = "-";          // 'R'/'Y' או "-"

    public static ClientState fromPlainText(String txt) {
        ClientState s = new ClientState();
        for (int r=0;r<6;r++) for (int c=0;c<7;c++) s.board[r][c]='.';

        if (txt == null || txt.isBlank()) return s;
        String[] lines = txt.trim().split("\\R");
        if (lines.length == 0 || lines[0].startsWith("ERROR")) { s.status = "ERROR"; return s; }

        int boardStart = -1;
        for (int i=1;i<lines.length;i++){
            String line = lines[i];
            if ("BOARD=".equals(line)) { boardStart = i+1; break; }
            int k=line.indexOf('='); if (k>0){
                String key = line.substring(0,k), val=line.substring(k+1);
                switch (key) {
                    case "ROOM"   -> s.room   = val;
                    case "STATUS" -> s.status = val;
                    case "TURN"   -> s.turn   = val.isEmpty()? '-' : val.charAt(0);
                    case "WINNER" -> s.winner = val;
                    case "ME"     -> s.me     = val;
                }
            }
        }
        if (boardStart>0 && boardStart+6<=lines.length) {
            for (int r=0;r<6;r++){
                char[] arr = lines[boardStart+r].toCharArray();
                for (int c=0;c<7 && c<arr.length;c++) s.board[r][c]=arr[c];
            }
        }
        return s;
    }
}
