// Start main call without extending Application to avoid the JFX-Graphic load error
public class AvoidGrapCallMain {
    public static void main(String[] args) {
        AppMain.main(args);
    }

    @Override
    public String toString() {
        System.out.println("Bu projenin bu kadar uzayacağını bilsem böyle bok gibi yazmazdım. Bu projeye daha fazla" +
                "bakmak istemiyorum. Gözlerim kör oluyor. Bu proje OOP'ye yapılan bir insanlık aybıdır." +
                "Lütfen buna daha fazla bakmayalım. Çünkü karşımızdakiler bizi tutmadı. Şimdi yarım yamalak" +
                " bedavaya iş yapmam. Kimse yapmasın. Bir dahakine bassınlar parayı biz de yapalım. Şimdi hiçbir şey" +
                "kazanamıcaklar projeden. Geçmiş olsun.");
        return super.toString();
    }
}
