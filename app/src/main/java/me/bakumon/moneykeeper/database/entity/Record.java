/*
 * Copyright 2018 Bakumon. https://github.com/Bakumon
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package me.bakumon.moneykeeper.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 记账记录
 *
 * @author bakumon https://bakumon.me
 */
@Entity(foreignKeys = @ForeignKey(
        entity = RecordType.class,
        parentColumns = "id",
        childColumns = "record_type_id",
        onDelete = ForeignKey.CASCADE),
        indices = {
            @Index(value = {"record_type_id"}),
            @Index(value = {"time"}),
            @Index(value = {"create_time"})
        })
public class Record implements Serializable {
    
    @PrimaryKey(autoGenerate = true)
    public int id;

    /**
     * 金额（单位：元）
     */
    public BigDecimal money;

    /**
     * 备注
     */
    public String remark;

    /**
     * 记账时间
     */
    public Date time;

    /**
     * 创建时间
     */
    @ColumnInfo(name = "create_time")
    public Date createTime;

    /**
     * 记账类型 ID
     */
    @ColumnInfo(name = "record_type_id")
    public int recordTypeId;

    public Record() {
        this.createTime = new Date();
    }

    public Record(BigDecimal money, String remark, Date time, int recordTypeId) {
        this.money = money;
        this.remark = remark;
        this.time = time;
        this.recordTypeId = recordTypeId;
        this.createTime = new Date();
    }

    @Override
    public String toString() {
        return "Record{" +
                "id=" + id +
                ", money=" + money +
                ", remark='" + remark + '\'' +
                ", time=" + time +
                ", createTime=" + createTime +
                ", recordTypeId=" + recordTypeId +
                '}';
    }
}
