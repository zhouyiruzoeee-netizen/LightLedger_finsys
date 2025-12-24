import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptVerify {
    public static void main(String[] args) {
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        String hash = "$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36Zf4Mxf7wHoS7VqZwbdqyy";
        System.out.println(enc.matches("123456", hash)); // 预期大概率是 false
        System.out.println(enc.encode("123456"));        // 生成一个可用的新hash
    }
}
