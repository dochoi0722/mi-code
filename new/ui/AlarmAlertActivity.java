/*
 * Copyright (c) 2010-2011, The MiCode Open Source Community (www.micode.net)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.micode.notes.ui;
//android.app 包含封装整个Android应用程序模型的高级类
import android.app.Activity;//是一个应用程序组件，它提供一个屏幕，用户可以通过该屏幕进行交互以执行某些操作
import android.app.AlertDialog;//对话框的一个子类，可以显示一个，两个或三个按钮。
//android.content 包含用于访问和发布设备上的数据的类
import android.content.Context;//接口有关应用程序环境的全局信息。
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;//用于允许对话框的创建者在单击对话框上的项目时运行一些代码的界面。
import android.content.DialogInterface.OnDismissListener;//界面用于允许对话创建者在对话被解除时运行一些代码。
import android.content.Intent;//意图是要执行的操作的抽象描述。
//android.media 提供管理音频和视频中各种媒体接口的类。
import android.media.AudioManager;//AudioManager提供对音量和铃声模式控制的访问。
import android.media.MediaPlayer;//MediaPlayer类可用于控制音频/视频文件和流的播放。
import android.media.RingtoneManager;//铃声管理器提供对铃声，通知和其他类型的声音的访问。
//android.net 除了正常的java.net。* API之外，有助于网络访问的类。
import android.net.Uri;//不可变的URI引用。
//android.os 在设备上提供基本的操作系统服务，消息传递和进程间通信。
import android.os.Bundle;//从字符串键到各种 Parcelable值的映射
import android.os.PowerManager;//该类可让您控制设备的电源状态。
//android.provider 提供便利课程以访问Android提供的内容提供者。
import android.provider.Settings;//设置提供程序包含全局系统级设备首选项。
//android.view 	提供公开处理屏幕布局和与用户交互的基本用户界面类的类。
import android.view.Window;//顶级窗口外观和行为策略的抽象基类。
import android.view.WindowManager;//应用程序用于与窗口管理器交谈的界面。

import net.micode.notes.R;
import net.micode.notes.data.Notes;
import net.micode.notes.tool.DataUtils;
//java.io 通过数据流，序列化和文件系统提供系统输入和输出。
import java.io.IOException;//表示发生了某种I / O异常。


public class AlarmAlertActivity extends Activity implements OnClickListener, OnDismissListener {
    private long mNoteId;
    private String mSnippet;
    private static final int SNIPPET_PREW_MAX_LEN = 60;
    MediaPlayer mPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {//首次创建活动时调用。这是您应该完成所有常规静态设置的地方:创建视图、将数据绑定到列表等。该方法还为您提供了一个包含活动先前冻结状态的包(如果有)。
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE/*标记为“无标题”功能，关闭屏幕顶部的标题*/);//启用扩展窗口功能。

        final Window win = getWindow();//检索活动的当前 Window 。
        win.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED/*窗口标志：当屏幕锁定时可以显示窗口的特殊标志。*/);//便捷功能按照标志中的规定设置标志位

        if (!isScreenOn()/*如果屏幕处于开启状态，则检查电源管理器*/) {
            win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON//窗口标志：只要此窗口对用户可见，请保持设备的屏幕亮起并亮起。
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON//窗口标志：当设置为窗口被添加或显示时，一旦窗口显示出来，系统就会捅动力管理器的用户活动（就好像用户唤醒了设备一样）来打开屏幕。
                    | WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON//窗口标志：只要该窗口对用户可见，允许锁定屏幕在屏幕开启时激活。
                    | WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR);//窗口标志：仅用于与 FLAG_LAYOUT_IN_SCREEN组合使用的特殊选项。
        }

        Intent intent = getIntent();//返回与此首选项关联的 Intent 

        try {
            mNoteId = Long.valueOf(intent.getData().getPathSegments().get(1)/*检索这个预期所运行的数据的解码的路径段*/);//转化成字符串形式
            mSnippet = DataUtils.getSnippetById(this.getContentResolver(), mNoteId);//这个类包含各种日期相关的实用程序，用于创建文本，如经过的时间和日期范围，一周中的几天和几个月的串行以及AM / PM文本等
            mSnippet = mSnippet.length() > SNIPPET_PREW_MAX_LEN ? mSnippet.substring(0,
                    SNIPPET_PREW_MAX_LEN) + getResources().getString(R.string.notelist_string_info)
                    : mSnippet;
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return;
        }

        mPlayer = new MediaPlayer();//MediaPlayer的类可用于控制音频/视频文件和流的播放。
        if (DataUtils.visibleInNoteDatabase(getContentResolver(), mNoteId, Notes.TYPE_NOTE)) {
            showActionDialog();
            playAlarmSound();
        } else {
            finish();
        }
    }

    private boolean isScreenOn() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE/*与 getSystemService(Class ) 一起使用来检索 PowerManager以控制电源管理，包括“唤醒锁定”，让您在运行长时间任务时保持设备开启。*/);//按类返回句柄到系统级服务。
        return pm.isScreenOn();
    }

    private void playAlarmSound() {
        Uri url = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM);//铃声管理，为某一铃声类型设置默认铃声

        int silentModeStreams = Settings.System.getInt(getContentResolver(),
                Settings.System.MODE_RINGER_STREAMS_AFFECTED, 0);//设置音频类型

        if ((silentModeStreams & (1 << AudioManager.STREAM_ALARM)) != 0) {
            mPlayer.setAudioStreamType(silentModeStreams);//设置此MediaPlayer的音频流类型。
        } else {
            mPlayer.setAudioStreamType(AudioManager.STREAM_ALARM);
        }
        try {
            mPlayer.setDataSource(this, url);
            mPlayer.prepare();
            mPlayer.setLooping(true);
            mPlayer.start();
        } catch (IllegalArgumentException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (SecurityException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IllegalStateException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    private void showActionDialog() {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);//为使用预警警报主题的警报预警创建内置器。
        dialog.setTitle(R.string.app_name);//设置对话框标题
        dialog.setMessage(mSnippet);//将消息设置为使用给定的资源ID显示。
        dialog.setPositiveButton(R.string.notealert_ok, this);//当按下按键的正面按钮时，设置一个侦听器被调用
        if (isScreenOn()) {
            dialog.setNegativeButton(R.string.notealert_enter, this);
        }
        dialog.show().setOnDismissListener(this);
    }

    public void onClick(DialogInterface dialog, int which) {//当首次提示中的按钮时，将调用此方法。
        switch (which) {
            case DialogInterface.BUTTON_NEGATIVE://收到点击的对话框.负号按钮的标识符
                Intent intent = new Intent(this, NoteEditActivity.class);
                intent.setAction(Intent.ACTION_VIEW);
                intent.putExtra(Intent.EXTRA_UID, mNoteId);
                startActivity(intent);
                break;
            default:
                break;
        }
    }

    public void onDismiss(DialogInterface dialog) {//当关联的菜单被解除时调用。
        stopAlarmSound();
        finish();
    }

    private void stopAlarmSound() {
        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer.release();
            mPlayer = null;
        }
    }
}
