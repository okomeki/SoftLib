/*
 * Copyright 2026 okome.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.siisise.block;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.siisise.io.Input;
import net.siisise.io.Output;

/**
 * 読み込み専用ブロックの連結
 */
public class ReadablePoolBlock extends ReadableBlock.AbstractReadableBlock implements Output {
    
    List<ReadableBlock> blocks = new ArrayList<>();
    int index = 0;
    long point = 0;
    
    public ReadablePoolBlock() {
    }

    /**
     * 前に追加.
     * ポイントは移動したくない
     * @param src ブロック
     */
    public void addDirectPrev(ReadableBlock src) {
        src.seek(0);
        blocks.add(0, src);
        index++;
    }
    
    public void addDirectNext(ReadableBlock src) {
        src.seek(0);
        blocks.add(src);
    }

    /**
     * 
     * @param buf
     * @param offset
     * @param length
     * @return 
     */
    @Override
    public int read(byte[] buf, int offset, int length) {
        int len = length;
        int bsize = blocks.size();
        
        ReadableBlock src;
        while (length > 0 && index < bsize) {
            src = blocks.get(index);
            long p = src.backLength();
            src.seek(point);
            
            int size = src.read(buf, offset, length);
            src.seek(p);
            offset += size;
            length -= size;
            point += size;
            if (src.length() == 0) {
                point = 0;
                index++;
            }
        }
        return len - length;
    }

    /**
     * 読めるサイズ.
     *
     * @return 
     */
    @Override
    public long length() {
        int s = blocks.size();
        if (blocks.get(index) == null) {
            return 0;
        }
        long len = blocks.get(index).size() - point;
        for (int i = index+1; i < s; i++) {
            ReadableBlock b = blocks.get(i);
            len += b.length() + b.backLength();
        }
        return len;
    }

    @Override
    public int backRead(byte[] buf, int offset, int length) {
        int len = length;
        int bsize = blocks.size();
        
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public long backLength() {
        long s = 0;
        for (int i = 0; i < index; i++) {
            ReadableBlock b = blocks.get(i);
            s += b.length() + b.backLength();
        }
        s += point;
        return s;
    }

    @Override
    public boolean isOpen() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void close() throws IOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void write(byte[] data, int offset, int length) {
        byte[] x = new byte[length];
        System.arraycopy(data, offset, x, 0, length);
        blocks.add(new ByteBlock(x));
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public long write(Input pac) {
        long length = pac.length();
        return write(pac, length);
    }

    @Override
    public long write(Input pac, long length) {
        ReadableBlock r;
        if (pac instanceof ReadableBlock) {
            r = (ReadableBlock)pac;
            long p = r.backLength();
            if (r.backLength() != 0 || r.length() != length) {
                r = r.sub(p, length);
            }
        } else {
            byte[] x = new byte[(int)length];
            length = pac.read(x);
            r = new ByteBlock(x, 0, length);
        }
        blocks.add(r);
        return length;
    }
    
}
