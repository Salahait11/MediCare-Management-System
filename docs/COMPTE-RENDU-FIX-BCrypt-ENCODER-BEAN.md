# COMPTE-RENDU DE CORRECTION - BCrypt encoder bean centralisé

## Problème constaté

Le rapport d'audit signalait un `BCryptPasswordEncoder` recréé au lieu d'un bean injecté. Le risque associé était surtout une incohérence de configuration et une dette de maintenance, pas un défaut fonctionnel.

## État vérifié

La configuration sécurité centralise déjà l'encodeur via un bean Spring dédié:

- `PasswordConfig` expose un `PasswordEncoder` singleton
- `SecurityConfig`, `UserService` et les autres consommateurs utilisent ce bean injecté

## Correction appliquée

- la ligne 32 de l'audit a été marquée comme corrigée
- la note de dette a été alignée pour décrire le bean `PasswordEncoder` centralisé

## Fichiers modifiés

- `docs/RAPPORT-AUDIT-PFE-PRODUCTION.md`

## Vérification

- revue ciblée du code de sécurité et des usages de `PasswordEncoder`
- aucun `new BCryptPasswordEncoder(...)` dispersé n'a été trouvé en dehors du bean central

## Impact audit

- l'item 32 passe en état corrigé
- la cohérence de configuration est maintenant documentée explicitement

## Formulation soutenance

L'encodeur bcrypt a été centralisé sous forme de bean Spring unique, puis injecté là où il est utilisé, ce qui évite les réinstanciations inutiles et clarifie la configuration de sécurité.

## Suite éventuelle

- conserver cette approche pour tout futur service manipulant des mots de passe ou des secrets
