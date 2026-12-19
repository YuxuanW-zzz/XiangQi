package edu.sustech.xiangqi.sound;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
public class SoundManager {
    public static final SoundManager INSTANCE = new SoundManager();
    private SoundManager(){
    }
    public static SoundManager getInstance() {
        return INSTANCE;
    }
    // 使用 Map 存储所有加载好的音效，Key 是名称，Value 是 Clip 对象
    private final Map<String, Clip> soundClips = new HashMap<>();
    
    // 单独存储背景音乐，因为 BGM 通常需要独立控制（如淡入淡出）
    private Clip bgmClip;

    /**
     * 1. 加载单个音效到内存中
     * @param name 音效的唯一标识名 (如 "shoot", "jump")
     * @param filePath 文件路径
     */
    public void loadSound(String name, String filePath) {
        if (soundClips.containsKey(name)) {
        return; // 已经加载过
        }
        try {
            File file = new File(filePath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
            
            // 获取音频格式
            AudioFormat format = audioStream.getFormat();
            //声明对应格式的clip
            DataLine.Info info = new DataLine.Info(Clip.class, format);
            //向系统音频设备申请对应的音频线路，强制转换为 Clip
            Clip clip = (Clip) AudioSystem.getLine(info);
            //把音频数据装进 clip
            clip.open(audioStream);
            
            // 存入 Map
            soundClips.put(name, clip);
            
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("加载音效失败 [" + name + "]: " + e.getMessage());
        }
    }

    /**
     * 2. 播放指定名称的音效
     * @param name 音效名称
     */
    public void playSound(String name) {
        Clip clip = soundClips.get(name);
        
        if (clip != null) {
            // 关键：每次播放前必须重置位置到开头，否则第二次播放没声音
            clip.setFramePosition(0);
            clip.start();
        } else {
            System.err.println("未找到音效: " + name);
        }
    }

    /**
     * 3. 循环播放指定音效 (适用于背景音或持续噪音)
     */
    public void loopSound(String name) {
        Clip clip = soundClips.get(name);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * 4. 停止指定音效
     */
    public void stopSound(String name) {
        Clip clip = soundClips.get(name);
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    /**
     * 5. 加载背景音乐 (BGM)
     */
    public void loadBGM(String filePath) {
        try {
            File file = new File(filePath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
            AudioFormat format = audioStream.getFormat();
            DataLine.Info info = new DataLine.Info(Clip.class, format);
            
            bgmClip = (Clip) AudioSystem.getLine(info);
            bgmClip.open(audioStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playBGM() {
        if (bgmClip != null) {
            bgmClip.setFramePosition(0);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void stopBGM() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
        }
    }

    /**
     * 关闭所有资源
     */
    public void closeAll() {
        for (Clip clip : soundClips.values()) {
            if (clip != null) clip.close();
        }
        if (bgmClip != null) bgmClip.close();
        System.out.println("所有音效资源已释放");
    }
    private float bgmVolume = 0.5f;   // 默认 50%

    /** volume: 0.0f ~ 1.0f */
    //dB = 20 * log10(线性音量)
    public void setBGMVolume(float volume) {
        bgmVolume = Math.max(0f, Math.min(1f, volume));

        if (bgmClip == null) {
            return; // 还没加载，先记住值，等 loadBGM 后应用
        }

        try {
            Control control = bgmClip.getControl(FloatControl.Type.MASTER_GAIN);
            if (!(control instanceof FloatControl)) {
                return; // 当前音频设备不支持音量控制
            }
            FloatControl gain = (FloatControl) control;

            float dB;
            if (bgmVolume <= 0f) {
                dB = gain.getMinimum();   // 0% 不能用 log10(0)
            } else {
                dB = (float) (20 * Math.log10(bgmVolume));
            }

            dB = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB));
            gain.setValue(dB);
        } catch (IllegalArgumentException e) {
            // 没有 MASTER_GAIN 控制时忽略
            System.err.println("BGM 不支持音量控制: " + e.getMessage());
        }
    }
}