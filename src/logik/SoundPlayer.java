package logik;

import javax.sound.sampled.*;
import java.io.File;

public class SoundPlayer {
    private Clip bgClip;
    private boolean isMusicMuted = false;

    public void playEffect(String filePath) {
        try {
            File soundFile = new File(filePath);
            if (!soundFile.exists()) {
                System.err.println("ФАЙЛ НЕ ЗНАЙДЕНО: " + soundFile.getAbsolutePath());
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();
        } catch (UnsupportedAudioFileException e) {
            System.err.println("НЕПІДТРИМУВАНИЙ ФОРМАТ  " + filePath);
        } catch (Exception e) {
            System.err.println("Помилка відтворення (" + filePath + "): " + e.getMessage());
        }
    }

    public void startBackgroundMusic(String filePath) {
        try {
            stopBackgroundMusic();
            File soundFile = new File(filePath);
            if (!soundFile.exists()) {
                System.err.println("ФОНОВИЙ ФАЙЛ НЕ ЗНАЙДЕНО: " + soundFile.getAbsolutePath());
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            bgClip = AudioSystem.getClip();
            bgClip.open(audioIn);
            bgClip.loop(Clip.LOOP_CONTINUOUSLY);
            if (!isMusicMuted) {
                bgClip.start();
            }
        } catch (Exception e) {
            System.err.println("Помилка фонової музики: " + e.getMessage());
        }
    }

    public boolean toggleBackgroundMusic() {
        isMusicMuted = !isMusicMuted;
        if (bgClip != null) {
            if (isMusicMuted) {
                bgClip.stop();
            } else {
                bgClip.loop(Clip.LOOP_CONTINUOUSLY);
                bgClip.start();
            }
        }
        return !isMusicMuted;
    }

    public void stopBackgroundMusic() {
        if (bgClip != null) {
            if (bgClip.isRunning()) {
                bgClip.stop();
            }
            bgClip.close();
        }
    }
}