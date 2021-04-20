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
import android.app.AlarmManager;//该课程提供对系统警报服务的访问。
import android.app.PendingIntent;//描述要执行的Intent和目标操作。
//android.content 包含用于访问和发布设备上的数据的类
import android.content.BroadcastReceiver;//将接收sendBroadcast（）发送的意图的代码的基类。
import android.content.ContentUris;//对于工作有用的工具方法 Uri方案：使用“内容”（//内容）的对象。
import android.content.Context;//接口有关应用程序环境的全局信息。
import android.content.Intent;//意图是要执行的操作的抽象描述。
//包含用于探索通过内容提供者返回的数据的类。
import android.database.Cursor;//封装鼠标光标位图表示的类。
import net.micode.notes.data.Notes;
import net.micode.notes.data.Notes.NoteColumns;


public class AlarmInitReceiver extends BroadcastReceiver {

    private static final String [] PROJECTION = new String [] {
        NoteColumns.ID,
        NoteColumns.ALERTED_DATE
    };

    private static final int COLUMN_ID                = 0;
    private static final int COLUMN_ALERTED_DATE      = 1;

    @Override
    public void onReceive(Context context, Intent intent) {//当BroadcastReceiver正在接收Intent广播时调用此方法。
        long currentDate = System.currentTimeMillis();//返回当前时间(以毫秒为单位)。
        Cursor c = context.getContentResolver().query(Notes.CONTENT_NOTE_URI,//为你的应用程序包返回一个ContentResolver实例,查询给定的URI，在结果集上返回 Cursor 。
                PROJECTION,
                NoteColumns.ALERTED_DATE + ">? AND " + NoteColumns.TYPE + "=" + Notes.TYPE_NOTE,
                new String[] { String.valueOf(currentDate) },
                null);

        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    long alertDate = c.getLong(COLUMN_ALERTED_DATE);
                    Intent sender = new Intent(context, AlarmReceiver.class);////返回与此首选项关联的 Intent 
                    sender.setData(ContentUris.withAppendedId(Notes.CONTENT_NOTE_URI, c.getLong(COLUMN_ID)));//将给定的ID追加到路径的末尾。
                    PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, sender, 0);//检索将执行广播的PendingIntent，例如调用 Context.sendBroadcast() 。
                    AlarmManager alermManager = (AlarmManager) context
                            .getSystemService(Context.ALARM_SERVICE);//对系统警报服务的访问,获取系统服务
                    alermManager.set(AlarmManager.RTC_WAKEUP, alertDate, pendingIntent);//直接回调版本 
                } while (c.moveToNext());
            }
            c.close();
        }
    }
}
