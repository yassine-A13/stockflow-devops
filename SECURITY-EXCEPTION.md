# Historique d’exception — Spring Framework 6.2.19

**Statut :** les trois CVE listées ont disparu du scan complet de l’image après migration locale de cette branche vers Spring Boot 4.0.11 / Spring Framework 7.0.12. Le scan de l’image avec Trivy 0.77.0 a relevé 0 vulnérabilité critique; 19 High, 22 Medium et 13 Low restent à examiner. Ce document conserve l’historique de l’exception Boot 3 et n’est pas une suppression Trivy.
**Composant :** `org.springframework:spring-webmvc:6.2.19`, apporté transitivement par `spring-boot-starter-web` et géré par le BOM Spring Boot 3.5.16.
**Résolution vérifiée le :** 2026-12-28, sur l’image locale reconstruite `stockflow-app:latest`.

## Vulnérabilités concernées

| CVE | Condition d’exploitation pertinente | Correctif indiqué par Spring |
| --- | --- | --- |
| CVE-2026-47884 | Usage de `XsltView` avec un mapping `/**` déclenchant le rendu d’une vue sans nom de vue explicite; risque SSRF/RCE. | 7.0.9 OSS; 6.2.20 Enterprise uniquement |
| CVE-2026-47890 | Émission de fragments de vues via SSE avec des données influencées par un attaquant; corruption du flux. | 7.0.9 OSS; 6.2.20 Enterprise uniquement |
| CVE-2026-59313 | Endpoints fonctionnels MVC (`RouterFunction`) envoyant du SSE en texte brut contenant des données contrôlées par un attaquant. | 7.0.9 OSS; 6.2.20 Enterprise uniquement |

Spring indique que 6.2.19 est la dernière version OSS de la branche 6.2; les correctifs 6.2.20 nécessitent Spring Enterprise. La version OSS corrigée 7.0.9 impose de migrer vers Spring Boot 4, incompatible avec la contrainte actuelle Boot 3.x. Aucun override de version Spring 7 n’est appliqué au BOM Boot 3, car cela créerait une combinaison non supportée.

## Évaluation de StockFlow

Le code actuel utilise des contrôleurs REST annotés. La recherche du code ne trouve pas d’usage de `XsltView`, `SseEmitter`, `ServerSentEvent`, `RouterFunction` ou `ResponseBodyEmitter`. Cela réduit l’exposition aux scénarios SSE et XSLT décrits par les avis, mais ne corrige pas le composant vulnérable et ne constitue pas une preuve d’absence de risque.

## Mesures temporaires

- Limiter l’exécution aux environnements de développement/évaluation contrôlés; ne pas exposer l’application à Internet ni la présenter comme corrigée.
- Ne pas ajouter de route `/**` avec rendu de vues, de `XsltView`, ni de flux SSE ou endpoints fonctionnels avant la mise à niveau.
- Garder Trivy activé et ses seuils inchangés. Cette note n’est pas une suppression Trivy; les jobs de scan concernés restent en échec jusqu’à la correction.
- Planifier la résolution par accès à Spring Enterprise 6.2.20 (compatible avec Boot 3, sous réserve de compatibilité du BOM et du dépôt) ou par migration testée vers Boot 4 / Framework 7.0.9.

## Références

- [CVE-2026-47884 — Spring](https://spring.io/security/cve-2026-47884/)
- [CVE-2026-47890 — Spring](https://spring.io/security/cve-2026-47890/)
- [CVE-2026-59313 — Spring](https://spring.io/security/cve-2026-59313/)
- [Support OSS de Spring Boot 3.5.16](https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now/)
- [Clarification Spring sur les correctifs de la branche 6.2](https://github.com/spring-projects/spring-framework/issues/37227)
