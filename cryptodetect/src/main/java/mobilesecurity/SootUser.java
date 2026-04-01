package mobilesecurity;

import sootup.callgraph.CallGraph;
import sootup.callgraph.ClassHierarchyAnalysisAlgorithm;
import sootup.core.model.Method;
import sootup.core.model.SootClass;
import sootup.core.model.SootMethod;
import sootup.core.model.SourceType;
import sootup.core.signatures.MethodSignature;
import sootup.java.bytecode.inputlocation.ApkAnalysisInputLocation;
import sootup.java.bytecode.inputlocation.PathBasedAnalysisInputLocation;
import sootup.jimple.parser.JimpleView;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.LinkedList;

public class SootUser {
    public static boolean isBoilerPlate(SootClass sc) {
        String name = sc.getName();
        if (name.startsWith("androidx")){ return true; }
        if (name.startsWith("kotlinx")){ return true; }
        if (name.startsWith("kotlin.")){ return true; }
        return false;
    }

	public static void main(String[] args){
          Path apkPath = Paths.get(args[0]);

          PathBasedAnalysisInputLocation loc = new ApkAnalysisInputLocation(apkPath, SourceType.Application);
          JimpleView jv = new JimpleView(loc);

          Collection<SootClass> classes = jv.getClasses();
          for (SootClass c : classes) {
              if (isBoilerPlate(c)) { continue; }
              for (SootMethod m : c.getMethods()) {
                  ClassHierarchyAnalysisAlgorithm cha;
                  cha = new ClassHierarchyAnalysisAlgorithm(jv);
                  LinkedList<MethodSignature> entries = new LinkedList<MethodSignature>();
                  entries.add(m.getSignature());
                  CallGraph cg = cha.initialize(entries);
                  for (MethodSignature ms : cg.getMethodSignatures()) {
                      if (ms.getDeclClassType().toString().startsWith("com.google.android.gms.ads.") ||
                              ms.getDeclClassType().toString().equals("com.appodeals.ads.Appodeal") ||
                              ms.getDeclClassType().toString().startsWith("com.facebook.ads.") ||
                              ms.getDeclClassType().toString().startsWith("com.appnext.nativeads.")) {
                          System.out.println("ADS DETECTED");
                          System.exit(0);
                      }
                  }
              }
          }
	}
}
