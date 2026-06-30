import static java.lang.System.out;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;

interface App {
  long HOST_NAME_MAX = 255;

  static void main(String... args) throws Throwable {

    var linker = Linker.nativeLinker();
    var systemLib = SymbolLookup
        .libraryLookup("/usr/lib/libSystem.dylib", Arena.global());
    var memory = systemLib
        .find("gethostname")
        .orElseThrow();

    var desc = FunctionDescriptor.of(
        ValueLayout.JAVA_INT, // return
        ValueLayout.ADDRESS, // name
        ValueLayout.JAVA_LONG // length
    );

    var handle = linker
        .downcallHandle(memory, desc);

    try (var arena = Arena.ofConfined()) {
      var response = arena.allocate(HOST_NAME_MAX + 1);
      handle.invoke(response, HOST_NAME_MAX);
      var hostname = response.getString(0);
      out.println(hostname);
    }
  }
}