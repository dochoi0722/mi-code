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

package net.micode.notes.data;

import android.content.Context;
//接口有关应用程序环境的全局信息。 这是一个抽象类，其实现由Android系统提供。
//它允许访问特定于应用程序的资源和类，以及对诸如启动活动，广播和接收意图等应用程序级操作的上调。

import android.database.Cursor;
//该接口提供对数据库查询返回的结果集的随机读写访问。
//游标实现不需要同步，因此使用Cursor时使用来自多个线程的Cursor的代码应该执行自己的同步。

import android.provider.ContactsContract.CommonDataKinds.Phone;
//代表电话号码的数据类型。

import android.provider.ContactsContract.Data;
//数据表的常量，其中包含绑定到原始联系人的数据点。
//数据表的每一行通常用于存储单个联系人信息（例如电话号码）及其关联的元数据（例如，它是工作还是家庭号码）。

import android.telephony.PhoneNumberUtils;
//处理电话号码字符串的各种实用程序。

import android.util.Log;
//用于发送日志输出的API。

import java.util.HashMap;
//基于哈希表的Map接口的实现。 此实现提供了所有可选映射操作，并允许null值和null密钥
//（ HashMap类大致相当于Hashtable ，除了它是不同步的并且允许空值。）这个类不能保证地图的顺序; 
//特别是，它不能保证订单会随着时间的推移保持不变。

public class Contact {
    private static HashMap<String, String> sContactCache;
//构建一个空的hashmap(联系人缓存)
    private static final String TAG = "Contact";
//声明一个TAG常量（联系人）

    private static final String CALLER_ID_SELECTION = "PHONE_NUMBERS_EQUAL(" + Phone.NUMBER
    + ",?) AND " + Data.MIMETYPE + "='" + Phone.CONTENT_ITEM_TYPE + "'"
    + " AND " + Data.RAW_CONTACT_ID + " IN "
            + "(SELECT raw_contact_id "
            + " FROM phone_lookup"
            + " WHERE min_match = '+')";
//CALLER_ID_SELECTION 来电显示选择
//PHONE_NUMBERS_EQUAL 电话号码等于

    public static String getContact(Context context, String phoneNumber) {
        if(sContactCache == null) {
            sContactCache = new HashMap<String, String>();
        }

        if(sContactCache.containsKey(phoneNumber)) {
            return sContactCache.get(phoneNumber);
        }
//获取联系人的电话号码

        String selection = CALLER_ID_SELECTION.replace("+",
                PhoneNumberUtils.toCallerIDMinMatch(phoneNumber));
//当前映射到指定值时替换指定键的条目。

        Cursor cursor = context.getContentResolver().query(
                Data.CONTENT_URI,
                new String [] { Phone.DISPLAY_NAME },
                selection,
                new String[] { phoneNumber },
                null);
//返回此光标数据中的更改通知将传递的URI

        if (cursor != null && cursor.moveToFirst()) {
//如果不为空且能将光标移到第一行
            try {
                String name = cursor.getString(0);
                sContactCache.put(phoneNumber, name);
                return name;
            } catch (IndexOutOfBoundsException e) {
                Log.e(TAG, " Cursor get string error " + e.toString());
                return null;
            } finally {
                cursor.close();
            }
//返回与号码匹配联系人的名字，若索引越界异常，则报错返回空，最后释放资源。
        } else {
            Log.d(TAG, "No contact matched with number:" + phoneNumber);
            return null;
        }
//没有联系人和这个号码匹配返回空
    }
}
