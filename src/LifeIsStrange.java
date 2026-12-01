import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.*;
import javax.microedition.media.Manager;
import javax.microedition.media.Player;
import java.io.InputStream;

/**
 * Life Is Strange Pocket Edition - Nokia Series 40 / MIDP 2.0.
 * Original interface artwork; user-supplied gallery and audio are loaded
 * from /gallery and /audio resources inside the JAR.
 */
public final class LifeIsStrange extends MIDlet {
    private LISCanvas canvas;

    public void startApp() {
        if (canvas == null) canvas = new LISCanvas(this);
        Display.getDisplay(this).setCurrent(canvas);
    }

    public void pauseApp() {
        if (canvas != null) canvas.stopAudio();
    }

    public void destroyApp(boolean unconditional) {
        if (canvas != null) canvas.stopAudio();
    }

    private static final class LISCanvas extends Canvas {
        private static final int HOME = 0, GALLERY = 1, MUSIC = 2, VOICES = 3, ABOUT = 4;
        private static final String[] MENU = {"MEMORIES", "SOUNDTRACKS", "VOICES", "ABOUT"};
        private static final String[] GALLERY_FILES = {
            "/gallery/01.png", "/gallery/02.png", "/gallery/03.png",
            "/gallery/04.png", "/gallery/05.png", "/gallery/06.png"
        };
        private static final String[] GALLERY_CAPTIONS = {
            "A quiet moment in Arcadia Bay", "The long way home",
            "A little blue reminder", "After the storm",
            "Somewhere between yesterday and tomorrow", "The memories stay"
        };
        private static final String[] MUSIC_FILES = {
            "/audio/music01.mp3", "/audio/music02.mp3", "/audio/music03.mp3", "/audio/music04.mp3"
        };
        private static final String[] MUSIC_NAMES = {
            "TRACK 01", "TRACK 02", "TRACK 03", "TRACK 04"
        };
        private static final String[] VOICE_FILES = {
            "/audio/max01.mp3", "/audio/max02.mp3",
            "/audio/chloe01.mp3", "/audio/chloe02.mp3"
        };
        private static final String[] VOICE_NAMES = {
            "MAX - CLIP 01", "MAX - CLIP 02",
            "CHLOE - CLIP 01", "CHLOE - CLIP 02"
        };

        private final MIDlet midlet;
        private int screen = HOME;
        private int selected = 0;
        private int galleryIndex = 0;
        private int audioIndex = 0;
        private int audioMode = MUSIC;
        private Player player;
        private boolean playing = false;
        private String status = "A moment frozen in time";
        private Image galleryImage;
        private int tick = 0;

        LISCanvas(MIDlet m) {
            midlet = m;
            setFullScreenMode(true);
        }

        protected void paint(Graphics g) {
            int w = getWidth(), h = getHeight();
            drawBackground(g, w, h);
            if (screen == HOME) drawHome(g, w, h);
            else if (screen == GALLERY) drawGallery(g, w, h);
            else if (screen == MUSIC || screen == VOICES) drawAudio(g, w, h);
            else drawAbout(g, w, h);
            drawFooter(g, w, h);
        }

        private void drawBackground(Graphics g, int w, int h) {
            g.setColor(18, 27, 43); g.fillRect(0, 0, w, h);
            g.setColor(31, 48, 69); g.fillRect(0, h / 4, w, h / 3);
            g.setColor(51, 65, 83); g.fillRect(0, h / 2, w, h / 4);
            g.setColor(25, 38, 53); g.fillRect(0, h * 3 / 4, w, h / 4);
            // Distant Arcadia Bay hills and a fading evening sky.
            g.setColor(67, 77, 96);
            g.fillArc(-w / 3, h / 3, w, h / 2, 0, 180);
            g.fillArc(w / 3, h / 3 - 4, w, h / 2, 0, 180);
            g.setColor(232, 174, 151);
            g.fillArc(w - 62, 19, 29, 29, 0, 360);
            g.setColor(245, 204, 177);
            g.fillArc(w - 57, 24, 19, 19, 0, 360);
            g.setColor(108, 143, 164);
            int bx = (w - 35) + (tick % 9);
            drawButterfly(g, bx, 73 + (tick % 5), 5);
            g.setColor(35, 51, 66);
            g.fillRect(0, h * 4 / 5, w, h / 5);
            g.setColor(120, 145, 151);
            for (int i = 0; i < 18; i++) {
                int x = (i * 31 + 7) % w;
                int y = h * 4 / 5 + (i % 3) * 7;
                g.drawLine(x, y, x + 9, y);
            }
        }

        private void drawButterfly(Graphics g, int x, int y, int s) {
            g.setColor(111, 178, 216);
            g.fillArc(x - s, y - s, s + 3, s + 5, 0, 360);
            g.fillArc(x + 1, y - s, s + 3, s + 5, 0, 360);
            g.fillArc(x - s, y + 1, s + 3, s + 4, 0, 360);
            g.fillArc(x + 1, y + 1, s + 3, s + 4, 0, 360);
            g.setColor(225, 235, 239);
            g.drawLine(x, y - 5, x, y + 7);
        }

        private void drawHome(Graphics g, int w, int h) {
            g.setColor(245, 239, 226);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_LARGE));
            g.drawString("LIFE IS STRANGE", w / 2, 13, Graphics.TOP | Graphics.HCENTER);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_ITALIC, Font.SIZE_SMALL));
            g.setColor(178, 199, 211);
            g.drawString("POCKET EDITION", w / 2, 34, Graphics.TOP | Graphics.HCENTER);
            int boxY = 69;
            for (int i = 0; i < MENU.length; i++) {
                int y = boxY + i * 29;
                if (i == selected) {
                    g.setColor(81, 126, 151);
                    g.fillRoundRect(34, y, w - 68, 24, 7, 7);
                    g.setColor(237, 244, 241);
                } else {
                    g.setColor(207, 215, 219);
                }
                g.setFont(Font.getFont(Font.FACE_SYSTEM, i == selected ? Font.STYLE_BOLD : Font.STYLE_PLAIN, Font.SIZE_MEDIUM));
                g.drawString((i == selected ? "> " : "  ") + MENU[i], w / 2, y + 4, Graphics.TOP | Graphics.HCENTER);
            }
            g.setColor(195, 204, 209);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("Some memories never fade.", w / 2, h - 49, Graphics.TOP | Graphics.HCENTER);
        }

        private void drawGallery(Graphics g, int w, int h) {
            header(g, w, "MEMORIES");
            if (galleryImage == null) {
                g.setColor(39, 54, 73); g.fillRoundRect(17, 49, w - 34, h - 105, 8, 8);
                // Original stylized Polaroid-style fallback illustration.
                g.setColor(223, 221, 210); g.fillRoundRect(w / 2 - 47, 61, 94, 93, 2, 2);
                g.setColor(43, 61, 81); g.fillRect(w / 2 - 40, 68, 80, 65);
                g.setColor(216, 168, 154); g.fillRect(w / 2 - 40, 68, 80, 23);
                g.setColor(87, 113, 125); g.fillArc(w / 2 - 52, 91, 105, 55, 0, 180);
                g.setColor(113, 174, 207); drawButterfly(g, w / 2 + 19, 91, 5);
                g.setColor(245, 239, 226);
                g.drawString("ADD YOUR PHOTOS", w / 2, 164, Graphics.TOP | Graphics.HCENTER);
            } else {
                int iw = galleryImage.getWidth(), ih = galleryImage.getHeight();
                int maxW = w - 22, maxH = h - 91;
                int dw = iw, dh = ih;
                if (dw > maxW || dh > maxH) {
                    if (dw * maxH > dh * maxW) { dh = dh * maxW / dw; dw = maxW; }
                    else { dw = dw * maxH / dh; dh = maxH; }
                }
                g.drawImage(galleryImage, w / 2, 51 + (maxH - dh) / 2, Graphics.TOP | Graphics.HCENTER);
            }
            g.setColor(242, 232, 218);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString(GALLERY_CAPTIONS[galleryIndex], w / 2, h - 55, Graphics.TOP | Graphics.HCENTER);
            g.setColor(167, 194, 207);
            g.drawString((galleryIndex + 1) + " / " + GALLERY_FILES.length, w / 2, h - 40, Graphics.TOP | Graphics.HCENTER);
        }

        private void drawAudio(Graphics g, int w, int h) {
            boolean voice = screen == VOICES;
            header(g, w, voice ? "VOICES" : "SOUNDTRACKS");
            String[] names = voice ? VOICE_NAMES : MUSIC_NAMES;
            for (int i = 0; i < names.length; i++) {
                int y = 58 + i * 29;
                if (i == audioIndex) {
                    g.setColor(76, 119, 145); g.fillRoundRect(13, y, w - 26, 24, 6, 6);
                    g.setColor(255, 245, 230);
                } else g.setColor(205, 216, 220);
                g.setFont(Font.getFont(Font.FACE_SYSTEM, i == audioIndex ? Font.STYLE_BOLD : Font.STYLE_PLAIN, Font.SIZE_SMALL));
                g.drawString((i == audioIndex ? (playing ? "♪ " : "> ") : "  ") + names[i], 22, y + 5, Graphics.TOP | Graphics.LEFT);
            }
            g.setColor(176, 197, 207);
            g.drawString(playing ? "NOW PLAYING" : "CENTER: PLAY / STOP", w / 2, h - 47, Graphics.TOP | Graphics.HCENTER);
            g.setColor(238, 220, 203);
            g.drawString(status, w / 2, h - 32, Graphics.TOP | Graphics.HCENTER);
        }

        private void drawAbout(Graphics g, int w, int h) {
            header(g, w, "ABOUT");
            g.setColor(235, 231, 218);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            g.drawString("A tiny Arcadia Bay companion", w / 2, 72, Graphics.TOP | Graphics.HCENTER);
            g.drawString("Made for Nokia 302", w / 2, 91, Graphics.TOP | Graphics.HCENTER);
            g.drawString("MIDP 2.0 / CLDC 1.1", w / 2, 110, Graphics.TOP | Graphics.HCENTER);
            g.drawString("Add your own gallery and audio", w / 2, 139, Graphics.TOP | Graphics.HCENTER);
            g.drawString("See README for file names.", w / 2, 156, Graphics.TOP | Graphics.HCENTER);
        }

        private void header(Graphics g, int w, String text) {
            g.setColor(245, 239, 226);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM));
            g.drawString(text, w / 2, 15, Graphics.TOP | Graphics.HCENTER);
            g.setColor(101, 139, 158); g.drawLine(14, 39, w - 14, 39);
        }

        private void drawFooter(Graphics g, int w, int h) {
            g.setColor(12, 19, 31); g.fillRect(0, h - 17, w, 17);
            g.setColor(190, 205, 211);
            g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
            String hint = screen == HOME ? "UP/DOWN  SELECT" :
                (screen == GALLERY ? "LEFT/RIGHT  BACK" :
                ((screen == MUSIC || screen == VOICES) ? "UP/DOWN  PLAY  BACK" : "BACK"));
            g.drawString(hint, w / 2, h - 15, Graphics.TOP | Graphics.HCENTER);
        }

        protected void keyPressed(int keyCode) {
            int action = getGameAction(keyCode);
            if (keyCode == KEY_NUM0 || action == LEFT && screen != GALLERY && screen != MUSIC && screen != VOICES) {
                goHome(); return;
            }
            if (screen == HOME) {
                if (action == UP || keyCode == KEY_NUM2) selected = (selected + MENU.length - 1) % MENU.length;
                else if (action == DOWN || keyCode == KEY_NUM8) selected = (selected + 1) % MENU.length;
                else if (action == FIRE || keyCode == KEY_NUM5) {
                    stopAudio();
                    if (selected == 0) { screen = GALLERY; galleryIndex = 0; loadGallery(); }
                    else if (selected == 1) { screen = MUSIC; audioIndex = 0; audioMode = MUSIC; status = "Choose a track"; }
                    else if (selected == 2) { screen = VOICES; audioIndex = 0; audioMode = VOICES; status = "Choose a voice clip"; }
                    else screen = ABOUT;
                }
            } else if (screen == GALLERY) {
                if (action == LEFT || keyCode == KEY_NUM4) { galleryIndex = (galleryIndex + GALLERY_FILES.length - 1) % GALLERY_FILES.length; loadGallery(); }
                else if (action == RIGHT || keyCode == KEY_NUM6) { galleryIndex = (galleryIndex + 1) % GALLERY_FILES.length; loadGallery(); }
                else if (action == FIRE || keyCode == KEY_NUM5) { galleryIndex = (galleryIndex + 1) % GALLERY_FILES.length; loadGallery(); }
                else if (action == DOWN || keyCode == KEY_NUM8) goHome();
            } else if (screen == MUSIC || screen == VOICES) {
                int count = screen == MUSIC ? MUSIC_FILES.length : VOICE_FILES.length;
                if (action == UP || keyCode == KEY_NUM2) { audioIndex = (audioIndex + count - 1) % count; stopAudio(); }
                else if (action == DOWN || keyCode == KEY_NUM8) { audioIndex = (audioIndex + 1) % count; stopAudio(); }
                else if (action == FIRE || keyCode == KEY_NUM5) { if (playing) stopAudio(); else playAudio(); }
                else if (action == LEFT || keyCode == KEY_NUM4 || action == DOWN && keyCode == KEY_NUM0) goHome();
            } else {
                if (action == FIRE || keyCode == KEY_NUM5 || action == LEFT || keyCode == KEY_NUM4) goHome();
            }
            repaint();
        }

        private void loadGallery() {
            galleryImage = null;
            InputStream in = null;
            try {
                in = getClass().getResourceAsStream(GALLERY_FILES[galleryIndex]);
                if (in != null) galleryImage = Image.createImage(in);
            } catch (Exception e) {
                galleryImage = null;
            } finally {
                if (in != null) try { in.close(); } catch (Exception e) { }
            }
        }

        private void playAudio() {
            stopAudio();
            String path;
            if (screen == MUSIC) path = MUSIC_FILES[audioIndex];
            else path = VOICE_FILES[audioIndex];
            InputStream in = null;
            try {
                in = getClass().getResourceAsStream(path);
                if (in == null) {
                    status = "Add audio file to res/audio";
                    playing = false;
                    return;
                }
                player = Manager.createPlayer(in, "audio/mpeg");
                player.realize();
                player.prefetch();
                player.start();
                playing = true;
                status = "Playing - press center to stop";
            } catch (Exception e) {
                status = "Audio unavailable on this device";
                playing = false;
                if (player != null) try { player.close(); } catch (Exception ignored) { }
                player = null;
            } finally {
                if (in != null) try { in.close(); } catch (Exception e) { }
            }
        }

        void stopAudio() {
            playing = false;
            if (player != null) {
                try { player.stop(); } catch (Exception e) { }
                try { player.close(); } catch (Exception e) { }
                player = null;
            }
        }

        private void goHome() {
            stopAudio();
            screen = HOME;
            repaint();
        }
    }
}
