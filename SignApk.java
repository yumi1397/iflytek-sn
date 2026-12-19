import com.android.apksig.ApkSigner;
import com.android.apksig.ApkSigner.SignerConfig;
import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.List;

public class SignApk {
    public static void main(String[] args) throws Exception {
        String ks = args[0], pass = args[1], alias = args[2], in = args[3], out = args[4];
        KeyStore keyStore = KeyStore.getInstance("JKS");
        FileInputStream fis = new FileInputStream(ks);
        keyStore.load(fis, pass.toCharArray());
        PrivateKey pk = (PrivateKey) keyStore.getKey(alias, pass.toCharArray());
        X509Certificate cert = (X509Certificate) keyStore.getCertificate(alias);
        List<X509Certificate> certs = Collections.singletonList(cert);
        SignerConfig sc = new SignerConfig.Builder(alias, pk, certs).build();
        List<SignerConfig> scs = Collections.singletonList(sc);
        ApkSigner.Builder b = new ApkSigner.Builder(scs);
        b.setInputApk(new File(in));
        b.setOutputApk(new File(out));
        b.setMinSdkVersion(22);
        b.setV1SigningEnabled(true);
        b.setV2SigningEnabled(true);
        b.setV3SigningEnabled(true);
        ApkSigner signer = b.build();
        signer.sign();
        System.out.println("signed v1+v2+v3: " + out);
    }
}
