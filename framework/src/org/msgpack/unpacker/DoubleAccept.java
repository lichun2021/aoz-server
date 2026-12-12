//
// MessagePack for Java
//
// Copyright (C) 2009-2011 FURUHASHI Sadayuki
//
//    Licensed under the Apache License, Version 2.0 (the "License");
//    you may not use this file except in compliance with the License.
//    You may obtain a copy of the License at
//
//        http://www.apache.org/licenses/LICENSE-2.0
//
//    Unless required by applicable law or agreed to in writing, software
//    distributed under the License is distributed on an "AS IS" BASIS,
//    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
//    See the License for the specific language governing permissions and
//    limitations under the License.
//
package org.msgpack.unpacker;

import java.io.IOException;

import org.msgpack.MessageTypeException;

final class DoubleAccept extends Accept {
    double value;

    void acceptFloat(float v) {
        this.value = (double) v;
    }

    void acceptDouble(double v) {
        this.value = v;
    }

    void acceptInteger(int v) {
        this.value = v;
    }

    void acceptInteger(short v) {
        this.value = v;
    }

    void acceptInteger(long v) {
        this.value = v;
    }

    void acceptInteger(byte v) {
        this.value = v;
    }

    void acceptUnsignedInteger(byte v) throws IOException {
        this.value = v;
    }

    void acceptUnsignedInteger(short v) throws IOException {
        this.value = v;
    }

    void acceptUnsignedInteger(int v) throws IOException {
        this.value = v;
    }

    void acceptUnsignedInteger(long v) throws IOException {
        this.value = v;
    }
}
