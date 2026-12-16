package com.highkeen.commons.file.storage.processor.helper;

import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import reactor.core.scheduler.Schedulers;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;

import reactor.core.publisher.Flux;

public class InputStreamUtils {
	public static InputStream getInputStreamFromFluxDataBuffer(Flux<DataBuffer> data) throws IOException {
	    PipedOutputStream osPipe = new PipedOutputStream();
	    PipedInputStream isPipe = new PipedInputStream(osPipe);

	    DataBufferUtils.write(data, osPipe)
	            .subscribeOn(Schedulers.boundedElastic())
	            .doOnComplete(() -> {
	                try {
	                    osPipe.close();
	                } catch (IOException ignored) {
	                }
	            })
	            .subscribe(DataBufferUtils.releaseConsumer());
	    return isPipe;
	}
}
