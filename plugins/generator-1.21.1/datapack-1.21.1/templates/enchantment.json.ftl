<#include "mcitems_json.ftl">

<#assign supportedItems = w.filterBrokenReferences(data.supportedItems)>
<#assign incompatibleEnchantments = w.filterBrokenReferences(data.incompatibleEnchantments)>

{
  <#if generator.getGeneratorFlavor() == "DATAPACK">
  "description": "${data.name?json_string}",
  <#else>
  "description": {
    "translate": "enchantment.${modid}.${registryname}"
  },
  </#if>
  <#if supportedItems?size == 1>
  "supported_items": "${mappedMCItemToRegistryName(supportedItems?first, true)}",
  <#else>
  "supported_items": [
    <#list supportedItems as supportedItem>"${mappedMCItemToRegistryName(supportedItem)}"<#sep>,</#list>
  ],
  </#if>
  "weight": ${data.weight},
  "max_level": ${data.maxLevel},
  "min_cost": {
    "base": 1,
    "per_level_above_first": 10
  },
  "max_cost": {
    "base": 6,
    "per_level_above_first": 10
  },
  "anvil_cost": ${data.anvilCost},
  "slots": [
    "${data.supportedSlots.getMappedValue(1)}"
  ],
  <#if incompatibleEnchantments?size == 1>
  "exclusive_set": "${generator.map(incompatibleEnchantments?first.getUnmappedValue(), "enchantments", 1)}"
  <#else>
  "exclusive_set": [
    <#list incompatibleEnchantments as incompatibleEnchantment>"${generator.map(incompatibleEnchantment.getUnmappedValue(), "enchantments", 1)}"<#sep>,</#list>
  ]
  </#if>
  <#if (data.damageModifier != 0) || (effectblocks?size != 0)>,
  "effects": {
  	<#if data.damageModifier != 0>
    "minecraft:damage_protection": [
      {
        "effect": {
          "type": "minecraft:add",
          "value": {
            "type": "minecraft:linear",
            "base": ${data.damageModifier},
            "per_level_above_first": ${data.damageModifier}
          }
        },
        "requirements": {
          "condition": "minecraft:damage_source_properties",
          "predicate": {
            "tags": [
              {
                "expected": false,
                "id": "minecraft:bypasses_invulnerability"
              }
            ]
          }
        }
      }
    ]<#if effectblocks?size != 0>,</#if>
    </#if>
    ${effectcode?remove_ending(",")}
  }
  </#if>
}