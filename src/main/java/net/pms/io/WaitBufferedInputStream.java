/*
 * This file is part of Universal Media Server, based on PS3 Media Server.
 *
 * This program is a free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; version 2 of the License only.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 51
 * Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package net.pms.io;

import java.io.IOException;
import java.io.InputStream;

public class WaitBufferedInputStream extends InputStream {
	private final BufferedOutputFile outputStream;
	private volatile long readCount;
	private volatile boolean closed;
	private boolean firstRead;

	public void setReadCount(long readCount) {
		this.readCount = readCount;
	}

	public long getReadCount() {
		return readCount;
	}

	WaitBufferedInputStream(BufferedOutputFile outputStream) {
		this.outputStream = outputStream;
		firstRead = true;
	}

	@Override
	public int read() throws IOException {
		if (closed) {
			return -1;
		}
		int r = outputStream.read(firstRead, getReadCount());
		if (r != -1) {
			setReadCount(getReadCount() + 1);
		}
		firstRead = false;
		return r;
	}

	@Override
	public int read(byte[] b, int off, int len) throws IOException {
		if (closed) {
			return len == 0 ? 0 : -1;
		}
		int returned = outputStream.read(firstRead, getReadCount(), b, off, len);
		if (returned != -1) {
			setReadCount(getReadCount() + returned);
		}
		firstRead = false;
		return returned;
	}

	@Override
	public int read(byte[] b) throws IOException {
		return read(b, 0, b.length);
	}

	@Override
	public int available() throws IOException {
		return (int) outputStream.getWriteCount();
	}

	@Override
	public void close() {
		closed = true;
		outputStream.removeInputStream(this);
	}
}

