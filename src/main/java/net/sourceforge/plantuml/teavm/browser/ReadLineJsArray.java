package net.sourceforge.plantuml.teavm.browser;

// ::uncomment when __TEAVM__
//import org.teavm.jso.JSBody;
//import org.teavm.jso.JSObject;
//
//import net.sourceforge.plantuml.preproc.ReadLine;
//import net.sourceforge.plantuml.text.StringLocated;
//import net.sourceforge.plantuml.utils.LineLocation;
//import net.sourceforge.plantuml.utils.LineLocationImpl;
//
///**
// * A {@link ReadLine} implementation that reads directly from a JavaScript
// * string array ({@link JSObject}) without any intermediate conversion.
// *
// * <p>This avoids the costly round-trip of joining lines into a single string,
// * converting to bytes, wrapping in streams, and then splitting back into lines.
// */
//public class ReadLineJsArray implements ReadLine {
//
//	@JSBody(params = "arr", script = "return arr.length;")
//	private static native int arrayLength(JSObject arr);
//
//	@JSBody(params = { "arr", "index" }, script = "return arr[index];")
//	private static native String arrayGet(JSObject arr, int index);
//
//	private final JSObject array;
//	private final int length;
//	private int index;
//	private LineLocationImpl location;
//
//	public ReadLineJsArray(JSObject array, String description, LineLocation parent) {
//		this.array = array;
//		this.length = arrayLength(array);
//		this.index = 0;
//		this.location = new LineLocationImpl(description, parent);
//	}
//
//	@Override
//	public StringLocated readLine() {
//		if (index >= length)
//			return null;
//		location = location.oneLineRead();
//		return new StringLocated(arrayGet(array, index++), location);
//	}
//
//	@Override
//	public void close() {
//		// Nothing to close
//	}
//
//}
// ::done
