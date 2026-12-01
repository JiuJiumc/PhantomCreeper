# PhantomCreeper 幻翼苦力怕 1.0.5-jiujiu.6
基于 che11111/PhantomCreeper 的维护源码，保留已有飞行修复及火把联动，默认以无实体烟花取代自爆，保留战斗伤害及旧版展示框保护。Java 25、Maven Wrapper、Paper API 1.21.4，目标运行环境 Folia 26.2。
Windows：mvnw.cmd -B -ntp clean package。Linux：sh mvnw -B -ntp clean package。输出 target/PhantomCreeper.jar。
包含插件源码、测试、资源、构建脚本。compile-deps/StarryHuanYi-api.jar 仅为编译接口，不是可安装的成品。其余依赖由 Maven 获取。

本次仅增加 JiuJiuHuanYi 新名称识别及新旧名称生命周期测试，保留原API编译依赖。
